using System.Security.Cryptography;
using ActivityMonitor.Core.Interfaces;

namespace ActivityMonitor.Infrastructure.Encryption;

/// <summary>
/// AES-256-GCM şifreleme servisi.
/// System.Security.Cryptography.AesGcm kullanır (platform bağımsız).
/// </summary>
public sealed class AesGcmEncryptionService : IEncryptionService
{
    private const int NonceSize = 12;   // 96-bit
    private const int TagSize = 16;     // 128-bit

    /// <summary>
    /// Veriyi AES-256-GCM ile şifreler.
    /// Her şifreleme için yeni rastgele nonce üretilir.
    /// </summary>
    public (byte[] CipherData, byte[] Nonce, byte[] AuthTag) Encrypt(byte[] plainData, byte[] key)
    {
        ArgumentNullException.ThrowIfNull(plainData);
        ArgumentNullException.ThrowIfNull(key);

        if (key.Length != 32)
            throw new ArgumentException("AES-256 için 32 byte (256-bit) anahtar gereklidir.", nameof(key));

        byte[] nonce = new byte[NonceSize];
        RandomNumberGenerator.Fill(nonce);

        byte[] cipherData = new byte[plainData.Length];
        byte[] authTag = new byte[TagSize];

        using var aesGcm = new AesGcm(key, TagSize);
        aesGcm.Encrypt(nonce, plainData, cipherData, authTag);

        return (cipherData, nonce, authTag);
    }

    /// <summary>
    /// AES-256-GCM ile şifrelenmiş veriyi deşifreler.
    /// AuthTag doğrulaması otomatik yapılır; başarısız olursa exception fırlatır.
    /// </summary>
    public byte[] Decrypt(byte[] cipherData, byte[] nonce, byte[] authTag, byte[] key)
    {
        ArgumentNullException.ThrowIfNull(cipherData);
        ArgumentNullException.ThrowIfNull(nonce);
        ArgumentNullException.ThrowIfNull(authTag);
        ArgumentNullException.ThrowIfNull(key);

        byte[] plainData = new byte[cipherData.Length];

        using var aesGcm = new AesGcm(key, TagSize);
        aesGcm.Decrypt(nonce, cipherData, authTag, plainData);

        return plainData;
    }
}
