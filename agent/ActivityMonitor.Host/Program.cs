using ActivityMonitor.Core.Interfaces;
using ActivityMonitor.Infrastructure;          // AgentConfiguration namespace
using ActivityMonitor.Infrastructure.Encryption;
using ActivityMonitor.Infrastructure.Http;
using ActivityMonitor.Infrastructure.Persistence;
using ActivityMonitor.Infrastructure.Stubs;
using ActivityMonitor.Infrastructure.Sync;
using Polly;
using Polly.Extensions.Http;
using Serilog;

#if WINDOWS
using ActivityMonitor.Windows;
#endif

#if MACOS
using ActivityMonitor.MacOS;
#endif

namespace ActivityMonitor.Host;

/// <summary>
/// ActivityMonitor Agent - Ana giriş noktası.
/// Windows Service veya macOS LaunchDaemon olarak çalışır.
/// </summary>
public static class Program
{
    public static async Task Main(string[] args)
    {
        Log.Logger = new LoggerConfiguration()
            .MinimumLevel.Information()
            .WriteTo.Console(outputTemplate:
                "[{Timestamp:HH:mm:ss} {Level:u3}] {Message:lj}{NewLine}{Exception}")
            .WriteTo.File("logs/activitymonitor-.log",
                rollingInterval: RollingInterval.Day,
                retainedFileCountLimit: 30)
            .CreateLogger();

        try
        {
            Log.Information("ActivityMonitor Agent v3.0.0 başlatılıyor...");
            Log.Information("Platform: {OS}", Environment.OSVersion);

            var host = CreateHostBuilder(args).Build();
            await host.RunAsync();
        }
        catch (Exception ex)
        {
            Log.Fatal(ex, "Agent başlatılamadı");
            Environment.Exit(1);
        }
        finally
        {
            await Log.CloseAndFlushAsync();
        }
    }

    private static IHostBuilder CreateHostBuilder(string[] args) =>
        Microsoft.Extensions.Hosting.Host.CreateDefaultBuilder(args)
            .UseSerilog()
            .UseWindowsService(options =>
            {
                options.ServiceName = "ActivityMonitor Agent";
            })
            .UseSystemd()
            .ConfigureServices((context, services) =>
            {
                // ============================================================
                // Konfigürasyon
                // ============================================================
                services.Configure<AgentConfiguration>(
                    context.Configuration.GetSection(AgentConfiguration.SectionName));

                // ============================================================
                // Infrastructure servisleri
                // ============================================================
                services.AddSingleton<IEncryptionService, AesGcmEncryptionService>();
                services.AddSingleton<ISyncRepository, SqliteRepository>();
                services.AddSingleton<SyncService>();

                // ============================================================
                // Platform-specific servisler
                // ============================================================
                RegisterPlatformServices(services);

                // ============================================================
                // HTTP istemcisi - mTLS konfigürasyonu
                // ============================================================
                services.AddHttpClient<IApiClient, ActivityMonitorApiClient>((serviceProvider, client) =>
                {
                    var config = serviceProvider
                        .GetRequiredService<Microsoft.Extensions.Options.IOptions<AgentConfiguration>>()
                        .Value;
                    client.BaseAddress = new Uri(config.ServerUrl);
                    client.Timeout = TimeSpan.FromSeconds(30);
                    client.DefaultRequestHeaders.Add("User-Agent",
                        $"ActivityMonitorAgent/{config.AgentVersion}");
                })
                .AddPolicyHandler(GetRetryPolicy())
                .ConfigurePrimaryHttpMessageHandler(serviceProvider =>
                {
                    var config = serviceProvider
                        .GetRequiredService<Microsoft.Extensions.Options.IOptions<AgentConfiguration>>()
                        .Value;

                    var handler = new HttpClientHandler();

                    if (!string.IsNullOrEmpty(config.CertificatePath) &&
                        File.Exists(config.CertificatePath))
                    {
                        try
                        {
                            var cert = new System.Security.Cryptography.X509Certificates.X509Certificate2(
                                config.CertificatePath,
                                config.CertificatePassword,
                                System.Security.Cryptography.X509Certificates.X509KeyStorageFlags.PersistKeySet);
                            handler.ClientCertificates.Add(cert);
                            Log.Information("mTLS sertifikası yüklendi: {Path}", config.CertificatePath);
                        }
                        catch (Exception ex)
                        {
                            Log.Warning(ex, "mTLS sertifikası yüklenemedi: {Path}", config.CertificatePath);
                        }
                    }
                    else
                    {
                        Log.Warning("mTLS sertifikası bulunamadı, sertifikasız bağlantı deneniyor");
                    }

                    // Development: self-signed sertifika kabul et
                    // Production'da kaldırın!
                    handler.ServerCertificateCustomValidationCallback =
                        HttpClientHandler.DangerousAcceptAnyServerCertificateValidator;

                    return handler;
                });

                // ============================================================
                // Worker Service
                // ============================================================
                services.AddHostedService<AgentWorker>();
            });

    /// <summary>
    /// Platform-specific IActivityMetricsCollector ve IScreenshotEngine implementasyonlarını kaydeder.
    /// Derleme zamanı direktifleri ile doğru platform seçilir.
    /// Desteklenmeyen platformlarda Null (stub) implementasyonlar kullanılır.
    /// </summary>
    private static void RegisterPlatformServices(IServiceCollection services)
    {
#if WINDOWS
        if (OperatingSystem.IsWindows())
        {
            Log.Information("Windows platform servisleri kaydediliyor...");
            services.AddSingleton<IActivityMetricsCollector, WindowsActivityCollector>();
            services.AddSingleton<IScreenshotEngine, WindowsScreenshotEngine>();
            return;
        }
#endif

#if MACOS
        if (OperatingSystem.IsMacOS())
        {
            Log.Information("macOS platform servisleri kaydediliyor...");
            services.AddSingleton<IActivityMetricsCollector, MacOsActivityCollector>();
            services.AddSingleton<IScreenshotEngine, NullScreenshotEngine>(); // macOS screenshot engine TODO
            return;
        }
#endif

        Log.Warning("Desteklenmeyen platform: {OS} - Stub servisler kullanılıyor", Environment.OSVersion);
        services.AddSingleton<IActivityMetricsCollector, NullActivityMetricsCollector>();
        services.AddSingleton<IScreenshotEngine, NullScreenshotEngine>();
    }

    private static IAsyncPolicy<HttpResponseMessage> GetRetryPolicy()
    {
        return HttpPolicyExtensions
            .HandleTransientHttpError()
            .WaitAndRetryAsync(
                retryCount: 6,
                sleepDurationProvider: attempt =>
                    TimeSpan.FromSeconds(Math.Pow(2, attempt)) +
                    TimeSpan.FromMilliseconds(Random.Shared.Next(0, 1000)),
                onRetry: (outcome, timespan, retryCount, context) =>
                {
                    Log.Warning("HTTP isteği başarısız, {RetryCount}. deneme {Delay:F1}s sonra...",
                        retryCount, timespan.TotalSeconds);
                });
    }
}
