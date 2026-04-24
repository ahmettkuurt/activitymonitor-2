using System.Text.Json.Serialization;

namespace ActivityMonitor.Core.Models;

/// <summary>
/// Bir uygulamada geçirilen süreyi temsil eden aktivite kaydı.
/// </summary>
public sealed record AppUsageRecord
{
    public Guid Id { get; init; } = Guid.NewGuid();
    public required string ApplicationName { get; init; }
    public string? WindowTitle { get; init; }
    public DateTimeOffset StartedAt { get; init; }
    public DateTimeOffset EndedAt { get; init; }
    public int KeystrokeCount { get; init; }
    public int MouseClickCount { get; init; }
    public int MouseScrollCount { get; init; }
    public bool AfkDuringSession { get; init; }

    /// <summary>Oturum süresi dakika cinsinden.</summary>
    [JsonIgnore]
    public double DurationMinutes => (EndedAt - StartedAt).TotalMinutes;

    /// <summary>APM (Actions Per Minute) hesaplar.</summary>
    [JsonIgnore]
    public double ActionsPerMinute => DurationMinutes > 0
        ? (KeystrokeCount + MouseClickCount) / DurationMinutes
        : 0;
}
