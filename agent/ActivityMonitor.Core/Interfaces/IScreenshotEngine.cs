using ActivityMonitor.Core.Models;

namespace ActivityMonitor.Core.Interfaces;

/// <summary>
/// Ekran görüntüsü yakalama ve şifreleme arayüzü.
///
/// KRİTİK: CaptureAndEncryptAsync her zaman await using ile çağrılmalıdır.
/// Dispose edilmezse Bitmap ve MemoryStream nesneleri LOH'ta birikerek
/// 1-2 saat içinde OutOfMemoryException'a yol açar.
/// </summary>
public interface IScreenshotEngine
{
    /// <summary>
    /// Ekranı yakalar ve AES-256-GCM ile şifreler.
    /// Dönen nesne IAsyncDisposable - await using zorunludur.
    /// </summary>
    Task<EncryptedScreenshot> CaptureAndEncryptAsync(
        Guid sessionId,
        byte[] masterKey,
        CancellationToken ct = default);
}
