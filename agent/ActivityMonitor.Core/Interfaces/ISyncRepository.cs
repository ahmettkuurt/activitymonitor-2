using ActivityMonitor.Core.Models;

namespace ActivityMonitor.Core.Interfaces;

/// <summary>
/// SQLite offline buffer yönetim arayüzü.
/// İnternet kesintisinde veriler burada birikir.
/// </summary>
public interface ISyncRepository
{
    /// <summary>Aktivite kaydını offline buffer'a ekler.</summary>
    Task BufferActivityAsync(ActivityBatch batch, CancellationToken ct = default);

    /// <summary>Ekran görüntüsünü offline buffer'a ekler.</summary>
    Task BufferScreenshotAsync(EncryptedScreenshot screenshot, CancellationToken ct = default);

    /// <summary>Gönderilmemiş kayıtların bir batch'ini döner.</summary>
    Task<IReadOnlyList<PendingPayload>> GetPendingBatchAsync(int batchSize, CancellationToken ct = default);

    /// <summary>Başarıyla gönderilen kayıtları işaretler.</summary>
    Task MarkSentAsync(IEnumerable<Guid> ids, CancellationToken ct = default);

    /// <summary>Retry sayısını artırır.</summary>
    Task IncrementRetryCountAsync(Guid id, CancellationToken ct = default);

    /// <summary>Bekleyen kayıt sayısını döner.</summary>
    Task<int> GetPendingCountAsync(CancellationToken ct = default);
}
