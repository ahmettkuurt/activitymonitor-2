using System.Net.Http.Json;
using System.Text;
using System.Text.Json;
using ActivityMonitor.Core.Interfaces;
using ActivityMonitor.Core.Models;
using Microsoft.Extensions.Logging;
using Microsoft.Extensions.Options;

namespace ActivityMonitor.Infrastructure.Http;

/// <summary>
/// Spring Boot API istemcisi.
/// mTLS sertifikası ile kimlik doğrulama yapılır.
/// </summary>
public sealed class ActivityMonitorApiClient : IApiClient
{
    private readonly HttpClient _httpClient;
    private readonly AgentConfiguration _config;
    private readonly ILogger<ActivityMonitorApiClient> _logger;

    public ActivityMonitorApiClient(
        HttpClient httpClient,
        IOptions<AgentConfiguration> config,
        ILogger<ActivityMonitorApiClient> logger)
    {
        _httpClient = httpClient;
        _config = config.Value;
        _logger = logger;
    }

    public async Task SendActivityBatchAsync(ActivityBatch batch, CancellationToken ct = default)
    {
        var payload = new
        {
            deviceId = batch.DeviceId,
            records = batch.Records.Select(r => new
            {
                id = r.Id,
                applicationName = r.ApplicationName,
                windowTitle = r.WindowTitle,
                startedAt = r.StartedAt,
                endedAt = r.EndedAt,
                keystrokeCount = r.KeystrokeCount,
                mouseClickCount = r.MouseClickCount,
                mouseScrollCount = r.MouseScrollCount,
                afkDuringSession = r.AfkDuringSession
            })
        };

        var response = await _httpClient.PostAsJsonAsync("/api/v1/activity", payload, ct);
        response.EnsureSuccessStatusCode();

        _logger.LogDebug("Aktivite batch gönderildi: {Count} kayıt", batch.Count);
    }

    public async Task SendScreenshotAsync(EncryptedScreenshot screenshot, CancellationToken ct = default)
    {
        using var content = new ByteArrayContent(screenshot.CipherData);
        content.Headers.ContentType = new System.Net.Http.Headers.MediaTypeHeaderValue("application/octet-stream");
        content.Headers.Add("X-Nonce", Convert.ToBase64String(screenshot.Nonce));
        content.Headers.Add("X-Auth-Tag", Convert.ToBase64String(screenshot.AuthTag));

        var response = await _httpClient.PostAsync("/api/v1/screenshots", content, ct);
        response.EnsureSuccessStatusCode();

        _logger.LogDebug("Ekran görüntüsü gönderildi: {Size} bytes", screenshot.SizeBytes);
    }

    public async Task SendLifecycleEventAsync(string eventType, string agentVersion, CancellationToken ct = default)
    {
        var payload = new
        {
            deviceId = _config.DeviceId,
            eventType,
            agentVersion,
            operatingSystem = Environment.OSVersion.ToString()
        };

        var response = await _httpClient.PostAsJsonAsync("/api/v1/lifecycle", payload, ct);
        response.EnsureSuccessStatusCode();

        _logger.LogInformation("Lifecycle event gönderildi: {EventType}", eventType);
    }

    public async Task<bool> CheckConnectivityAsync(CancellationToken ct = default)
    {
        try
        {
            var response = await _httpClient.GetAsync("/actuator/health", ct);
            return response.IsSuccessStatusCode;
        }
        catch
        {
            return false;
        }
    }
}
