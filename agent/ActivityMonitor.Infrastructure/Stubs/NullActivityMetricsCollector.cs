using ActivityMonitor.Core.Interfaces;
using ActivityMonitor.Core.Models;
using Microsoft.Extensions.Logging;

namespace ActivityMonitor.Infrastructure.Stubs;

/// <summary>
/// Desteklenmeyen platformlar için boş IActivityMetricsCollector implementasyonu.
/// Gerçek veri toplamaz, sadece uyarı loglar.
/// </summary>
public sealed class NullActivityMetricsCollector : IActivityMetricsCollector
{
    private readonly ILogger<NullActivityMetricsCollector> _logger;

    public NullActivityMetricsCollector(ILogger<NullActivityMetricsCollector> logger)
    {
        _logger = logger;
        _logger.LogWarning("NullActivityMetricsCollector kullanılıyor - bu platform desteklenmiyor");
    }

    public Task<AppUsageRecord> GetCurrentWindowAsync(CancellationToken ct = default)
    {
        return Task.FromResult(new AppUsageRecord
        {
            ApplicationName = "Unknown",
            WindowTitle = null,
            StartedAt = DateTimeOffset.UtcNow,
            EndedAt = DateTimeOffset.UtcNow,
            KeystrokeCount = 0,
            MouseClickCount = 0,
            MouseScrollCount = 0,
            AfkDuringSession = false
        });
    }

    public Task<AfkStatus> GetAfkStatusAsync(TimeSpan threshold, CancellationToken ct = default)
    {
        return Task.FromResult(new AfkStatus
        {
            IsAfk = false,
            LastInputTime = DateTimeOffset.UtcNow,
            IdleDuration = TimeSpan.Zero
        });
    }

    public Task<InputMetrics> GetInputMetricsAsync(CancellationToken ct = default)
    {
        return Task.FromResult(new InputMetrics
        {
            KeystrokeCount = 0,
            MouseClickCount = 0,
            MouseScrollCount = 0,
            MeasuredAt = DateTimeOffset.UtcNow   // InputMetrics.MeasuredAt (CollectedAt değil)
        });
    }
}
