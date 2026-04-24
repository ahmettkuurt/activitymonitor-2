namespace ActivityMonitor.Infrastructure;

/// <summary>
/// Ajan konfigürasyon modeli.
/// appsettings.json'dan IOptions pattern ile yüklenir.
/// </summary>
public sealed class AgentConfiguration
{
    public const string SectionName = "Agent";

    /// <summary>Spring Boot API URL'i.</summary>
    public string ServerUrl { get; set; } = "https://api.activitymonitor.corp:8080";

    /// <summary>mTLS istemci sertifikası yolu (.pfx).</summary>
    public string CertificatePath { get; set; } = "client.pfx";

    /// <summary>Sertifika şifresi (environment variable'dan okunmalı).</summary>
    public string? CertificatePassword { get; set; }

    /// <summary>Aktivite toplama aralığı (saniye).</summary>
    public int CollectionIntervalSeconds { get; set; } = 5;

    /// <summary>Ekran görüntüsü yakalama aralığı (saniye).</summary>
    public int ScreenshotIntervalSeconds { get; set; } = 300;

    /// <summary>Senkronizasyon aralığı (saniye).</summary>
    public int SyncIntervalSeconds { get; set; } = 30;

    /// <summary>AFK eşik süresi (dakika).</summary>
    public int AfkThresholdMinutes { get; set; } = 5;

    /// <summary>Senkronizasyon batch boyutu.</summary>
    public int SyncBatchSize { get; set; } = 50;

    /// <summary>Maksimum yeniden deneme sayısı.</summary>
    public int MaxRetries { get; set; } = 6;

    /// <summary>SQLite veritabanı dosya yolu.</summary>
    public string SqliteDbPath { get; set; } = "activitymonitor.db";

    /// <summary>Cihaz ID'si (ilk çalıştırmada oluşturulur).</summary>
    public Guid DeviceId { get; set; } = Guid.NewGuid();

    /// <summary>Ajan versiyonu.</summary>
    public string AgentVersion { get; set; } = "3.0.0";
}
