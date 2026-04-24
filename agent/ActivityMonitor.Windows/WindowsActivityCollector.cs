using System.Diagnostics;
using System.Text;
using ActivityMonitor.Core.Interfaces;
using ActivityMonitor.Core.Models;
using Microsoft.Extensions.Logging;

namespace ActivityMonitor.Windows;

/// <summary>
/// Windows platformu aktivite metrikleri toplayıcısı.
/// Win32 API P/Invoke kullanır.
/// </summary>
public sealed class WindowsActivityCollector : IActivityMetricsCollector
{
    private readonly ILogger<WindowsActivityCollector> _logger;
    private int _keystrokeCount;
    private int _mouseClickCount;
    private int _mouseScrollCount;
    private DateTimeOffset _sessionStart = DateTimeOffset.UtcNow;

    public WindowsActivityCollector(ILogger<WindowsActivityCollector> logger)
    {
        _logger = logger;
    }

    public Task<AppUsageRecord> GetCurrentWindowAsync(CancellationToken ct = default)
    {
        try
        {
            nint hwnd = NativeMethods.GetForegroundWindow();
            if (hwnd == nint.Zero)
            {
                return Task.FromResult(CreateEmptyRecord());
            }

            // Pencere başlığı
            var titleBuilder = new StringBuilder(256);
            NativeMethods.GetWindowTextW(hwnd, titleBuilder, titleBuilder.Capacity);
            string windowTitle = titleBuilder.ToString();

            // Process adı
            NativeMethods.GetWindowThreadProcessId(hwnd, out uint processId);
            string applicationName = GetProcessName((int)processId);

            var record = new AppUsageRecord
            {
                ApplicationName = applicationName,
                WindowTitle = windowTitle,
                StartedAt = _sessionStart,
                EndedAt = DateTimeOffset.UtcNow,
                KeystrokeCount = Interlocked.Exchange(ref _keystrokeCount, 0),
                MouseClickCount = Interlocked.Exchange(ref _mouseClickCount, 0),
                MouseScrollCount = Interlocked.Exchange(ref _mouseScrollCount, 0)
            };

            _sessionStart = DateTimeOffset.UtcNow;
            return Task.FromResult(record);
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "Pencere bilgisi alınamadı");
            return Task.FromResult(CreateEmptyRecord());
        }
    }

    public Task<AfkStatus> GetAfkStatusAsync(TimeSpan threshold, CancellationToken ct = default)
    {
        var lastInput = new NativeMethods.LASTINPUTINFO
        {
            cbSize = (uint)System.Runtime.InteropServices.Marshal.SizeOf<NativeMethods.LASTINPUTINFO>()
        };

        NativeMethods.GetLastInputInfo(ref lastInput);
        uint tickCount = NativeMethods.GetTickCount();
        uint idleMs = tickCount - lastInput.dwTime;
        var idleDuration = TimeSpan.FromMilliseconds(idleMs);

        return Task.FromResult(new AfkStatus
        {
            IsAfk = idleDuration >= threshold,
            IdleDuration = idleDuration,
            LastInputTime = DateTimeOffset.UtcNow - idleDuration
        });
    }

    public Task<InputMetrics> GetInputMetricsAsync(CancellationToken ct = default)
    {
        return Task.FromResult(new InputMetrics
        {
            KeystrokeCount = _keystrokeCount,
            MouseClickCount = _mouseClickCount,
            MouseScrollCount = _mouseScrollCount,
            MeasuredAt = DateTimeOffset.UtcNow
        });
    }

    /// <summary>Klavye tuşuna basıldığında çağrılır (hook callback'ten).</summary>
    public void OnKeystroke() => Interlocked.Increment(ref _keystrokeCount);

    /// <summary>Fare tıklamasında çağrılır (hook callback'ten).</summary>
    public void OnMouseClick() => Interlocked.Increment(ref _mouseClickCount);

    /// <summary>Fare kaydırmasında çağrılır (hook callback'ten).</summary>
    public void OnMouseScroll() => Interlocked.Increment(ref _mouseScrollCount);

    private static string GetProcessName(int processId)
    {
        try
        {
            using var process = Process.GetProcessById(processId);
            return process.ProcessName;
        }
        catch
        {
            return "Unknown";
        }
    }

    private static AppUsageRecord CreateEmptyRecord() => new()
    {
        ApplicationName = "Idle",
        WindowTitle = null,
        StartedAt = DateTimeOffset.UtcNow,
        EndedAt = DateTimeOffset.UtcNow
    };
}
