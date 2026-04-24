using ActivityMonitor.Core.Models;

namespace ActivityMonitor.Core.Interfaces;

/// <summary>
/// Spring Boot API istemci arayüzü.
/// mTLS ile kimlik doğrulama yapılır.
/// </summary>
public interface IApiClient
{
    /// <summary>Aktivite batch'ini API'ye gönderir.</summary>
    Task SendActivityBatchAsync(ActivityBatch batch, CancellationToken ct = default);

    /// <summary>Şifreli ekran görüntüsünü API'ye gönderir.</summary>
    Task SendScreenshotAsync(EncryptedScreenshot screenshot, CancellationToken ct = default);

    /// <summary>Yaşam döngüsü olayını API'ye gönderir.</summary>
    Task SendLifecycleEventAsync(string eventType, string agentVersion, CancellationToken ct = default);

    /// <summary>API bağlantısını kontrol eder.</summary>
    Task<bool> CheckConnectivityAsync(CancellationToken ct = default);
}
