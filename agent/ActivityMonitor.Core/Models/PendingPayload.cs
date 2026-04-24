namespace ActivityMonitor.Core.Models;

/// <summary>
/// SQLite offline buffer'da bekleyen veri yükü.
/// </summary>
public sealed record PendingPayload
{
    public Guid Id { get; init; } = Guid.NewGuid();
    public required byte[] Payload { get; init; }    // JSON serialize edilmiş veri
    public PayloadType Type { get; init; }
    public long CreatedAt { get; init; }             // Unix timestamp ms
    public int RetryCount { get; init; }
    public long? SentAt { get; init; }               // NULL = henüz gönderilmedi

    public enum PayloadType
    {
        ActivityBatch,
        Screenshot,
        LifecycleEvent
    }
}
