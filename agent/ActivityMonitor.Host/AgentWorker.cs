using ActivityMonitor.Core.Interfaces;
using ActivityMonitor.Core.Models;
using ActivityMonitor.Infrastructure;
using ActivityMonitor.Infrastructure.Sync;
using Microsoft.Extensions.Options;

namespace ActivityMonitor.Host;

/// <summary>
/// Ana Worker Service.
/// 3 ayrı PeriodicTimer ile çalışır:
/// - Aktivite toplama: 5 saniye
/// - Senkronizasyon: 30 saniye
/// - Ekran görüntüsü: 5 dakika
/// </summary>
public sealed class AgentWorker : BackgroundService
{
    private readonly IActivityMetricsCollector _metricsCollector;
    private readonly IScreenshotEngine _screenshotEngine;
    private readonly ISyncRepository _syncRepository;
    private readonly IApiClient _apiClient;
    private readonly SyncService _syncService;
    private readonly AgentConfiguration _config;
    private readonly ILogger<AgentWorker> _logger;

    private readonly List<AppUsageRecord> _pendingRecords = new();
    private readonly Guid _sessionId = Guid.NewGuid();
    private byte[] _masterKey = new byte[32];

    public AgentWorker(
        IActivityMetricsCollector metricsCollector,
        IScreenshotEngine screenshotEngine,
        ISyncRepository syncRepository,
        IApiClient apiClient,
        SyncService syncService,
        IOptions<AgentConfiguration> config,
        ILogger<AgentWorker> logger)
    {
        _metricsCollector = metricsCollector;
        _screenshotEngine = screenshotEngine;
        _syncRepository = syncRepository;
        _apiClient = apiClient;
        _syncService = syncService;
        _config = config.Value;
        _logger = logger;

        // Development: rastgele master key
        // Production: OS Keystore'dan alınmalı (DPAPI / macOS Keychain)
        System.Security.Cryptography.RandomNumberGenerator.Fill(_masterKey);
    }

    protected override async Task ExecuteAsync(CancellationToken stoppingToken)
    {
        _logger.LogInformation("AgentWorker başlatıldı. DeviceId: {DeviceId}", _config.DeviceId);

        // Başlatma lifecycle event'i gönder
        await SendLifecycleEventSafeAsync("AGENT_START", stoppingToken);

        // 3 paralel timer başlat
        await Task.WhenAll(
            RunActivityCollectionLoopAsync(stoppingToken),
            RunSyncLoopAsync(stoppingToken),
            RunScreenshotLoopAsync(stoppingToken)
        );
    }

    /// <summary>Aktivite toplama döngüsü - 5 saniyede bir.</summary>
    private async Task RunActivityCollectionLoopAsync(CancellationToken ct)
    {
        using var timer = new PeriodicTimer(
            TimeSpan.FromSeconds(_config.CollectionIntervalSeconds));

        while (await timer.WaitForNextTickAsync(ct))
        {
            try
            {
                var afkStatus = await _metricsCollector.GetAfkStatusAsync(
                    TimeSpan.FromMinutes(_config.AfkThresholdMinutes), ct);

                var record = await _metricsCollector.GetCurrentWindowAsync(ct);

                // AFK durumunu kayda ekle
                var finalRecord = record with { AfkDuringSession = afkStatus.IsAfk };
                _pendingRecords.Add(finalRecord);

                // Batch boyutuna ulaşınca flush et
                if (_pendingRecords.Count >= _config.SyncBatchSize)
                {
                    await FlushActivityBatchAsync(ct);
                }
            }
            catch (OperationCanceledException) { break; }
            catch (Exception ex)
            {
                _logger.LogError(ex, "Aktivite toplama hatası");
            }
        }

        // Çıkarken kalan kayıtları flush et
        if (_pendingRecords.Count > 0)
        {
            await FlushActivityBatchAsync(CancellationToken.None);
        }
    }

    /// <summary>Senkronizasyon döngüsü - 30 saniyede bir.</summary>
    private async Task RunSyncLoopAsync(CancellationToken ct)
    {
        using var timer = new PeriodicTimer(
            TimeSpan.FromSeconds(_config.SyncIntervalSeconds));

        while (await timer.WaitForNextTickAsync(ct))
        {
            try
            {
                if (_pendingRecords.Count > 0)
                {
                    await FlushActivityBatchAsync(ct);
                }

                // SQLite buffer'dan API'ye senkronize et
                await _syncService.SyncPendingAsync(ct);
            }
            catch (OperationCanceledException) { break; }
            catch (Exception ex)
            {
                _logger.LogError(ex, "Senkronizasyon hatası");
            }
        }
    }

    /// <summary>
    /// Ekran görüntüsü döngüsü - 5 dakikada bir.
    /// KRİTİK: await using zorunludur - LOH birikimini önler.
    /// </summary>
    private async Task RunScreenshotLoopAsync(CancellationToken ct)
    {
        using var timer = new PeriodicTimer(
            TimeSpan.FromSeconds(_config.ScreenshotIntervalSeconds));

        while (await timer.WaitForNextTickAsync(ct))
        {
            try
            {
                // await using: Dispose edilmezse Bitmap/MemoryStream LOH'ta birikir
                await using var screenshot = await _screenshotEngine.CaptureAndEncryptAsync(
                    _sessionId, _masterKey, ct);

                // Stub/desteklenmeyen platform: boş screenshot'ı atla
                if (screenshot.SizeBytes == 0)
                {
                    _logger.LogDebug("Ekran görüntüsü boş (desteklenmeyen platform), atlanıyor");
                    continue;
                }

                // Doğrudan göndermeyi dene; başarısız olursa buffer'a al
                try
                {
                    await _apiClient.SendScreenshotAsync(screenshot, ct);
                    _logger.LogDebug("Ekran görüntüsü gönderildi: {Size} bytes", screenshot.SizeBytes);
                }
                catch (Exception ex)
                {
                    _logger.LogWarning("Ekran görüntüsü gönderilemedi, buffer'a alındı: {Error}", ex.Message);
                    await _syncRepository.BufferScreenshotAsync(screenshot, ct);
                }
            }
            catch (OperationCanceledException) { break; }
            catch (Exception ex)
            {
                _logger.LogError(ex, "Ekran görüntüsü yakalama hatası");
            }
        }
    }

    private async Task FlushActivityBatchAsync(CancellationToken ct)
    {
        if (_pendingRecords.Count == 0) return;

        var batch = new ActivityBatch
        {
            DeviceId = _config.DeviceId,
            Records = _pendingRecords.ToList()
        };
        _pendingRecords.Clear();

        try
        {
            await _apiClient.SendActivityBatchAsync(batch, ct);
        }
        catch
        {
            await _syncRepository.BufferActivityAsync(batch, ct);
        }
    }

    private async Task SendLifecycleEventSafeAsync(string eventType, CancellationToken ct)
    {
        try
        {
            await _apiClient.SendLifecycleEventAsync(eventType, _config.AgentVersion, ct);
        }
        catch (Exception ex)
        {
            _logger.LogWarning("Lifecycle event gönderilemedi: {Error}", ex.Message);
        }
    }

    public override async Task StopAsync(CancellationToken cancellationToken)
    {
        _logger.LogInformation("AgentWorker durduruluyor...");
        await SendLifecycleEventSafeAsync("AGENT_STOP", CancellationToken.None);

        // Master key'i bellekten temizle
        Array.Clear(_masterKey, 0, _masterKey.Length);

        await base.StopAsync(cancellationToken);
    }
}
