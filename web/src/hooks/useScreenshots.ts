import { useQuery, useMutation } from '@tanstack/react-query'
import { screenshotApi } from '@/services/api'
import type { ScreenshotQueryParams } from '@/types'

export function useScreenshots(params: ScreenshotQueryParams) {
  return useQuery({
    queryKey: ['screenshots', params],
    queryFn: () => screenshotApi.getList(params),
    enabled: !!params.deviceId && !!params.from && !!params.to,
    staleTime: 60_000,
  })
}

/**
 * Base64 string'i ArrayBuffer'a çevirir.
 */
function base64ToArrayBuffer(base64: string): ArrayBuffer {
  const binaryString = atob(base64)
  const bytes = new Uint8Array(binaryString.length)
  for (let i = 0; i < binaryString.length; i++) {
    bytes[i] = binaryString.charCodeAt(i)
  }
  return bytes.buffer
}

/**
 * Ekran görüntüsü indirme ve deşifre hook'u.
 *
 * Güvenlik mimarisi:
 * 1. Backend presigned URL + nonce + authTag döner
 * 2. Tarayıcı şifreli veriyi S3'ten indirir
 * 3. WebCrypto API ile AES-256-GCM deşifre yapılır
 * 4. Deşifre edilmiş görüntü blob URL olarak açılır
 *
 * NOT: Master key yönetimi şu an için demo amaçlıdır.
 * Production'da key derivation için PBKDF2/HKDF kullanılmalıdır.
 */
export function useScreenshotDownload() {
  return useMutation({
    mutationFn: async (screenshotId: string) => {
      // 1. Backend'den presigned URL ve şifreleme metadata'sını al
      const downloadInfo = await screenshotApi.getDownloadUrl(screenshotId)

      // 2. Şifreli veriyi S3'ten indir
      const encryptedResponse = await fetch(downloadInfo.presignedUrl)
      if (!encryptedResponse.ok) {
        throw new Error(`Şifreli veri indirilemedi: ${encryptedResponse.status}`)
      }
      const encryptedData = await encryptedResponse.arrayBuffer()

      // 3. WebCrypto API ile deşifre et (AES-256-GCM)
      // NOT: Gerçek implementasyonda key, güvenli bir kaynaktan türetilmelidir
      // Demo: localStorage'dan key al (production'da kullanmayın!)
      const keyMaterial = localStorage.getItem('am_demo_key')
      if (!keyMaterial) {
        // Demo key yoksa presigned URL'i doğrudan aç (şifreli görüntü)
        console.warn('[Screenshot] Demo key bulunamadı, şifreli URL açılıyor')
        window.open(downloadInfo.presignedUrl, '_blank', 'noopener,noreferrer')
        return downloadInfo
      }

      try {
        const keyBytes = base64ToArrayBuffer(keyMaterial)
        const cryptoKey = await crypto.subtle.importKey(
          'raw',
          keyBytes,
          { name: 'AES-GCM' },
          false,
          ['decrypt']
        )

        const nonce = base64ToArrayBuffer(downloadInfo.nonceBase64)
        const authTag = base64ToArrayBuffer(downloadInfo.authTagBase64)

        // AES-GCM: ciphertext + authTag birleşik olarak decrypt edilir
        // Spring Boot agent, ciphertext ve authTag'i ayrı gönderir
        // Birleştir: ciphertext || authTag
        const combined = new Uint8Array(encryptedData.byteLength + authTag.byteLength)
        combined.set(new Uint8Array(encryptedData), 0)
        combined.set(new Uint8Array(authTag), encryptedData.byteLength)

        const decryptedData = await crypto.subtle.decrypt(
          { name: 'AES-GCM', iv: nonce },
          cryptoKey,
          combined.buffer
        )

        // 4. Deşifre edilmiş JPEG'i blob URL olarak aç
        const blob = new Blob([decryptedData], { type: 'image/jpeg' })
        const blobUrl = URL.createObjectURL(blob)
        window.open(blobUrl, '_blank', 'noopener,noreferrer')

        // Blob URL'i 60 saniye sonra temizle
        setTimeout(() => URL.revokeObjectURL(blobUrl), 60_000)
      } catch (err) {
        console.error('[Screenshot] Deşifre hatası:', err)
        // Deşifre başarısız olursa presigned URL'i aç
        window.open(downloadInfo.presignedUrl, '_blank', 'noopener,noreferrer')
      }

      return downloadInfo
    },
  })
}
