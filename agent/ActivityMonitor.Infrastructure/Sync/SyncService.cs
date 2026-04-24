using ActivityMonitor.Core.Interfaces;
using ActivityMonitor.Core.Models;
using Microsoft.Extensions.Logging;
using Microsoft.Extensions.Options;
using Polly;
using Polly.Retry;
using System.Text.Json;

namespace ActivityMonitor.Infrastructure.Sync;

/// <summary>
/// Offline-first veri senkronizasyon servisi.
/// Polly exponential backoff + jitter ile retry politikası uygular.
/// </summary>
public sealed class SyncService
{
    private readonly ISyncRepository _repository;
    private readonly IApiClient _apiClient;
    private readonly AgentConfiguration _config;
    private readonly ILogger<SyncService> _logger;
    private readonly AsyncRetryPolicy _retryPolicy;

    public SyncService(
        ISyncRepository repository,
        IApiClient apiClient,
        IOptions<AgentConfiguration> config,
        ILogger<SyncService> logger)
    {
        _repository = repository;
        _apiClient = apiClient;
        _config = config.Value;
        _logger = logger;
        _retryPolicy = BuildRetryPolicy();
    }

    /// <summary>
    /// Bekleyen kayıtları API'ye senkronize eder.
    /// Bağlantı yoksa sessizce çıkar; bir sonraki çevrimde tekrar dener.
    /// </summary>
    public async Task SyncPendingAsync(CancellationToken ct = default)
    {
        bool isConnected = await _apiClient.CheckConnectivityAsync(ct);
        if (!isConnected)
        {
            int pendingCount = await _repository.GetPendingCountAsync(ct);
            _logger.LogDebug("API bağlantısı yok. Bekleyen kayıt: {Count}", pendingCount);
            return;
        }

        var pending = await _repository.GetPendingBatchAsync(_config.SyncBatchSize, ct);
        if (pending.Count == 0) return;

        _logger.LogInformation("Senkronizasyon başladı: {Count} kayıt", pending.Count);

        var sentIds = new List<Guid>();
        foreach (var payload in pending)
        {
            try
            {
                await _retryPolicy.ExecuteAsync(async () =>
                {
                    await SendPayloadAsync(payload, ct);
                });
                sentIds.Add(payload.Id);
            }
            catch (Exception ex)
            {
                _logger.LogWarning("Payload gönderilemedi: id={Id}, hata={Error}",
                    payload.Id, ex.Message);
                await _repository.IncrementRetryCountAsync(payload.Id, ct);
            }
        }

        if (sentIds.Count > 0)
        {
            await _repository.MarkSentAsync(sentIds, ct);
            _logger.LogInformation("Senkronizasyon tamamlandı: {Count}/{Total} başarılı",
                sentIds.Count, pending.Count);
        }
    }

    private async Task SendPayloadAsync(PendingPayload payload, CancellationToken ct)
    {
        switch (payload.Type)
        {
            case PendingPayload.PayloadType.ActivityBatch:
                var batch = JsonSerializer.Deserialize<ActivityBatch>(payload.Payload)
                    ?? throw new InvalidOperationException("ActivityBatch deserialize edilemedi");
                await _apiClient.SendActivityBatchAsync(batch, ct);
                break;

            case PendingPayload.PayloadType.LifecycleEvent:
                await _apiClient.SendLifecycleEventAsync("AGENT_START", _config.AgentVersion, ct);
                break;

            default:
                _logger.LogWarning("Bilinmeyen payload tipi: {Type}", payload.Type);
                break;
        }
    }

    private AsyncRetryPolicy BuildRetryPolicy()
    {
        // Exponential backoff: 2s, 4s, 8s, 16s, 32s, 64s + jitter
        return Policy
            .Handle<HttpRequestException>()
            .Or<TaskCanceledException>()
            .WaitAndRetryAsync(
                retryCount: _config.MaxRetries,
                sleepDurationProvider: attempt =>
                {
                    var baseDelay = TimeSpan.FromSeconds(Math.Pow(2, attempt));
                    var jitter = TimeSpan.FromMilliseconds(Random.Shared.Next(0, 1000));
                    return baseDelay + jitter;
                },
                onRetry: (exception, delay, attempt, _) =>
                {
                    _logger.LogWarning(
                        "Retry {Attempt}/{Max}: {Error}. {Delay}s sonra tekrar deneniyor.",
                        attempt, _config.MaxRetries, exception.Message, delay.TotalSeconds);
                });
    }
}
