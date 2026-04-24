namespace ActivityMonitor.Core.Interfaces;

/// <summary>
/// AES-256-GCM şifreleme/deşifreleme arayüzü.
/// </summary>
public interface IEncryptionService
{
    /// <summary>
    /// Veriyi AES-256-GCM ile şifreler.
    /// </summary>
    /// <returns>(cipherData, nonce, authTag) tuple'ı</returns>
    (byte[] CipherData, byte[] Nonce, byte[] AuthTag) Encrypt(byte[] plainData, byte[] key);

    /// <summary>
    /// AES-256-GCM ile şifrelenmiş veriyi deşifreler.
    /// </summary>
    byte[] Decrypt(byte[] cipherData, byte[] nonce, byte[] authTag, byte[] key);
}
