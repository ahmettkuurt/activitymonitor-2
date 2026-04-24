namespace ActivityMonitor.Core.Models;

/// <summary>
/// API'ye toplu gönderilecek aktivite kayıtları.
/// </summary>
public sealed record ActivityBatch
{
    public Guid DeviceId { get; init; }
    public required IReadOnlyList<AppUsageRecord> Records { get; init; }
    public DateTimeOffset CreatedAt { get; init; } = DateTimeOffset.UtcNow;

    public int Count => Records.Count;
}
