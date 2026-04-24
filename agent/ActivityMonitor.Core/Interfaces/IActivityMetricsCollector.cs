using ActivityMonitor.Core.Models;

namespace ActivityMonitor.Core.Interfaces;

/// <summary>
/// Platform bağımsız aktivite metrikleri toplama arayüzü.
/// Windows ve macOS implementasyonları bu arayüzü uygular.
/// </summary>
public interface IActivityMetricsCollector
{
    /// <summary>Şu anda aktif pencereyi ve uygulamayı döner.</summary>
    Task<AppUsageRecord> GetCurrentWindowAsync(CancellationToken ct = default);

    /// <summary>Kullanıcının AFK durumunu döner.</summary>
    Task<AfkStatus> GetAfkStatusAsync(TimeSpan threshold, CancellationToken ct = default);

    /// <summary>Son ölçüm aralığındaki giriş metriklerini döner.</summary>
    Task<InputMetrics> GetInputMetricsAsync(CancellationToken ct = default);
}
