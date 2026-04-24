using ActivityMonitor.Core.Interfaces;
using ActivityMonitor.Core.Models;
using Microsoft.Extensions.Logging;

namespace ActivityMonitor.Infrastructure.Stubs;

/// <summary>
/// Desteklenmeyen platformlar için boş IScreenshotEngine implementasyonu.
/// CaptureAndEncryptAsync çağrıldığında boş bir EncryptedScreenshot döner.
/// </summary>
public sealed class NullScreenshotEngine : IScreenshotEngine
{
    private readonly ILogger<NullScreenshotEngine> _logger;

    public NullScreenshotEngine(ILogger<NullScreenshotEngine> logger)
    {
        _logger = logger;
        _logger.LogWarning("NullScreenshotEngine kullanılıyor - ekran görüntüsü alınamıyor");
    }

    public Task<EncryptedScreenshot> CaptureAndEncryptAsync(
        Guid sessionId,
        byte[] masterKey,
        CancellationToken ct = default)
    {
        _logger.LogDebug("NullScreenshotEngine: Ekran görüntüsü alınamıyor (desteklenmeyen platform)");

        // Boş şifreli screenshot döner - SizeBytes == 0 ise AgentWorker tarafından skip edilir
        var empty = new EncryptedScreenshot
        {
            SessionId = sessionId,
            CipherData = Array.Empty<byte>(),
            Nonce = Array.Empty<byte>(),
            AuthTag = Array.Empty<byte>(),
            CapturedAt = DateTimeOffset.UtcNow,
        };

        return Task.FromResult(empty);
    }
}
