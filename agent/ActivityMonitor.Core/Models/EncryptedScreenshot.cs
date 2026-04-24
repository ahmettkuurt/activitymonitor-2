namespace ActivityMonitor.Core.Models;

/// <summary>
/// AES-256-GCM ile şifrelenmiş ekran görüntüsü.
/// IAsyncDisposable ile bellek yönetimi zorunludur.
///
/// KRİTİK: Bu nesne using bloğu içinde kullanılmalıdır.
/// Dispose edilmezse LOH (Large Object Heap) birikimi oluşur.
/// </summary>
public sealed class EncryptedScreenshot : IAsyncDisposable
{
    public Guid SessionId { get; init; }
    public required byte[] CipherData { get; init; }
    public required byte[] Nonce { get; init; }      // 96-bit AES-GCM nonce
    public required byte[] AuthTag { get; init; }    // 128-bit authentication tag
    public DateTimeOffset CapturedAt { get; init; } = DateTimeOffset.UtcNow;
    public long SizeBytes => CipherData.LongLength;

    private bool _disposed;

    public ValueTask DisposeAsync()
    {
        if (!_disposed)
        {
            _disposed = true;
            // Hassas veriyi bellekten temizle
            Array.Clear(CipherData, 0, CipherData.Length);
            Array.Clear(Nonce, 0, Nonce.Length);
            Array.Clear(AuthTag, 0, AuthTag.Length);
        }
        return ValueTask.CompletedTask;
    }
}
