using System.Drawing;
using System.Drawing.Imaging;
using ActivityMonitor.Core.Interfaces;
using ActivityMonitor.Core.Models;
using Microsoft.Extensions.Logging;

namespace ActivityMonitor.Windows;

/// <summary>
/// Windows GDI ekran yakalama ve AES-256-GCM şifreleme motoru.
///
/// KRİTİK: CaptureAndEncryptAsync dönen EncryptedScreenshot await using ile kullanılmalıdır.
/// Bitmap ve MemoryStream nesneleri Dispose edilmezse LOH birikimi oluşur.
/// </summary>
public sealed class WindowsScreenshotEngine : IScreenshotEngine
{
    private readonly IEncryptionService _encryptionService;
    private readonly ILogger<WindowsScreenshotEngine> _logger;

    public WindowsScreenshotEngine(
        IEncryptionService encryptionService,
        ILogger<WindowsScreenshotEngine> logger)
    {
        _encryptionService = encryptionService;
        _logger = logger;
    }

    public async Task<EncryptedScreenshot> CaptureAndEncryptAsync(
        Guid sessionId,
        byte[] masterKey,
        CancellationToken ct = default)
    {
        // KRİTİK: Bitmap ve MemoryStream using ile sarılmalıdır
        int screenWidth = NativeMethods.GetSystemMetrics(NativeMethods.SM_CXSCREEN);
        int screenHeight = NativeMethods.GetSystemMetrics(NativeMethods.SM_CYSCREEN);

        byte[] imageBytes;

        // GDI ekran yakalama
        nint screenDC = NativeMethods.GetDC(nint.Zero);
        nint memDC = NativeMethods.CreateCompatibleDC(screenDC);
        nint bitmap = NativeMethods.CreateCompatibleBitmap(screenDC, screenWidth, screenHeight);
        nint oldBitmap = NativeMethods.SelectObject(memDC, bitmap);

        try
        {
            NativeMethods.BitBlt(memDC, 0, 0, screenWidth, screenHeight,
                screenDC, 0, 0, NativeMethods.SRCCOPY);

            // Bitmap'i JPEG'e dönüştür
            using var bmp = Image.FromHbitmap(bitmap);
            await using var ms = new MemoryStream();
            bmp.Save(ms, ImageFormat.Jpeg);
            imageBytes = ms.ToArray();
        }
        finally
        {
            NativeMethods.SelectObject(memDC, oldBitmap);
            NativeMethods.DeleteObject(bitmap);
            NativeMethods.DeleteDC(memDC);
            NativeMethods.ReleaseDC(nint.Zero, screenDC);
        }

        // AES-256-GCM ile şifrele
        var (cipherData, nonce, authTag) = _encryptionService.Encrypt(imageBytes, masterKey);

        // Açık veriyi bellekten temizle
        Array.Clear(imageBytes, 0, imageBytes.Length);

        _logger.LogDebug("Ekran görüntüsü yakalandı ve şifrelendi: {Size} bytes", cipherData.Length);

        return new EncryptedScreenshot
        {
            SessionId = sessionId,
            CipherData = cipherData,
            Nonce = nonce,
            AuthTag = authTag
        };
    }
}
