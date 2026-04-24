namespace ActivityMonitor.Core.Models;

/// <summary>
/// Klavye ve fare giriş metrikleri.
/// </summary>
public sealed record InputMetrics
{
    public int KeystrokeCount { get; init; }
    public int MouseClickCount { get; init; }
    public int MouseScrollCount { get; init; }
    public DateTimeOffset MeasuredAt { get; init; } = DateTimeOffset.UtcNow;

    /// <summary>Toplam eylem sayısı.</summary>
    public int TotalActions => KeystrokeCount + MouseClickCount + MouseScrollCount;
}
