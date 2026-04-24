namespace ActivityMonitor.Core.Models;

/// <summary>
/// Kullanıcının AFK (Away From Keyboard) durumu.
/// </summary>
public sealed record AfkStatus
{
    public bool IsAfk { get; init; }
    public TimeSpan IdleDuration { get; init; }
    public DateTimeOffset LastInputTime { get; init; }
}
