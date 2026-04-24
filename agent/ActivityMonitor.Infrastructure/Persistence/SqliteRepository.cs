using System.Text.Json;
using ActivityMonitor.Core.Interfaces;
using ActivityMonitor.Core.Models;
using Microsoft.Data.Sqlite;
using Microsoft.Extensions.Logging;
using Microsoft.Extensions.Options;

namespace ActivityMonitor.Infrastructure.Persistence;

/// <summary>
/// SQLite tabanlı offline buffer repository.
/// İnternet kesintisinde veriler burada birikir; bağlantı sağlandığında senkronize edilir.
/// </summary>
public sealed class SqliteRepository : ISyncRepository, IDisposable
{
    private readonly string _connectionString;
    private readonly ILogger<SqliteRepository> _logger;
    private bool _disposed;

    public SqliteRepository(IOptions<AgentConfiguration> config, ILogger<SqliteRepository> logger)
    {
        _logger = logger;
        string dbPath = config.Value.SqliteDbPath ?? "activitymonitor.db";
        _connectionString = $"Data Source={dbPath};Mode=ReadWriteCreate;";
        InitializeDatabase();
    }

    private void InitializeDatabase()
    {
        using var connection = new SqliteConnection(_connectionString);
        connection.Open();

        using var cmd = connection.CreateCommand();
        cmd.CommandText = """
            CREATE TABLE IF NOT EXISTS PendingActivity (
                Id TEXT PRIMARY KEY,
                Payload BLOB NOT NULL,
                Type TEXT NOT NULL DEFAULT 'ActivityBatch',
                CreatedAt INTEGER NOT NULL,
                RetryCount INTEGER DEFAULT 0,
                SentAt INTEGER
            );

            CREATE INDEX IF NOT EXISTS idx_pending
            ON PendingActivity(SentAt)
            WHERE SentAt IS NULL;
            """;
        cmd.ExecuteNonQuery();
        _logger.LogInformation("SQLite veritabanı başlatıldı.");
    }

    public async Task BufferActivityAsync(ActivityBatch batch, CancellationToken ct = default)
    {
        var payload = JsonSerializer.SerializeToUtf8Bytes(batch);
        await InsertPendingAsync(Guid.NewGuid(), payload, PendingPayload.PayloadType.ActivityBatch, ct);
    }

    public async Task BufferScreenshotAsync(EncryptedScreenshot screenshot, CancellationToken ct = default)
    {
        // Ekran görüntüsü için sadece metadata buffer'a alınır
        var metadata = new { screenshot.SessionId, screenshot.CapturedAt, screenshot.SizeBytes };
        var payload = JsonSerializer.SerializeToUtf8Bytes(metadata);
        await InsertPendingAsync(screenshot.SessionId, payload, PendingPayload.PayloadType.Screenshot, ct);
    }

    private async Task InsertPendingAsync(Guid id, byte[] payload, PendingPayload.PayloadType type, CancellationToken ct)
    {
        await using var connection = new SqliteConnection(_connectionString);
        await connection.OpenAsync(ct);

        await using var cmd = connection.CreateCommand();
        cmd.CommandText = """
            INSERT OR REPLACE INTO PendingActivity (Id, Payload, Type, CreatedAt, RetryCount)
            VALUES (@id, @payload, @type, @createdAt, 0)
            """;
        cmd.Parameters.AddWithValue("@id", id.ToString());
        cmd.Parameters.AddWithValue("@payload", payload);
        cmd.Parameters.AddWithValue("@type", type.ToString());
        cmd.Parameters.AddWithValue("@createdAt", DateTimeOffset.UtcNow.ToUnixTimeMilliseconds());

        await cmd.ExecuteNonQueryAsync(ct);
    }

    public async Task<IReadOnlyList<PendingPayload>> GetPendingBatchAsync(int batchSize, CancellationToken ct = default)
    {
        var results = new List<PendingPayload>();

        await using var connection = new SqliteConnection(_connectionString);
        await connection.OpenAsync(ct);

        await using var cmd = connection.CreateCommand();
        cmd.CommandText = """
            SELECT Id, Payload, Type, CreatedAt, RetryCount
            FROM PendingActivity
            WHERE SentAt IS NULL
            ORDER BY CreatedAt ASC
            LIMIT @batchSize
            """;
        cmd.Parameters.AddWithValue("@batchSize", batchSize);

        await using var reader = await cmd.ExecuteReaderAsync(ct);
        while (await reader.ReadAsync(ct))
        {
            results.Add(new PendingPayload
            {
                Id = Guid.Parse(reader.GetString(0)),
                Payload = (byte[])reader["Payload"],
                Type = Enum.Parse<PendingPayload.PayloadType>(reader.GetString(2)),
                CreatedAt = reader.GetInt64(3),
                RetryCount = reader.GetInt32(4)
            });
        }

        return results;
    }

    public async Task MarkSentAsync(IEnumerable<Guid> ids, CancellationToken ct = default)
    {
        await using var connection = new SqliteConnection(_connectionString);
        await connection.OpenAsync(ct);

        long sentAt = DateTimeOffset.UtcNow.ToUnixTimeMilliseconds();

        foreach (var id in ids)
        {
            await using var cmd = connection.CreateCommand();
            cmd.CommandText = "UPDATE PendingActivity SET SentAt = @sentAt WHERE Id = @id";
            cmd.Parameters.AddWithValue("@sentAt", sentAt);
            cmd.Parameters.AddWithValue("@id", id.ToString());
            await cmd.ExecuteNonQueryAsync(ct);
        }
    }

    public async Task IncrementRetryCountAsync(Guid id, CancellationToken ct = default)
    {
        await using var connection = new SqliteConnection(_connectionString);
        await connection.OpenAsync(ct);

        await using var cmd = connection.CreateCommand();
        cmd.CommandText = "UPDATE PendingActivity SET RetryCount = RetryCount + 1 WHERE Id = @id";
        cmd.Parameters.AddWithValue("@id", id.ToString());
        await cmd.ExecuteNonQueryAsync(ct);
    }

    public async Task<int> GetPendingCountAsync(CancellationToken ct = default)
    {
        await using var connection = new SqliteConnection(_connectionString);
        await connection.OpenAsync(ct);

        await using var cmd = connection.CreateCommand();
        cmd.CommandText = "SELECT COUNT(*) FROM PendingActivity WHERE SentAt IS NULL";
        var result = await cmd.ExecuteScalarAsync(ct);
        return Convert.ToInt32(result);
    }

    public void Dispose()
    {
        if (!_disposed)
        {
            _disposed = true;
        }
    }
}
