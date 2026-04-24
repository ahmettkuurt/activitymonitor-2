package com.activitymonitor.adapters.storage;

import com.activitymonitor.adapters.persistence.entity.ScreenshotEntity;
import com.activitymonitor.adapters.persistence.repository.ScreenshotRepository;
import com.activitymonitor.domain.model.Screenshot;
import com.activitymonitor.domain.port.out.ScreenshotStoragePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * AWS S3 / MinIO ekran görüntüsü depolama adaptörü.
 * Şifreli görüntüyü S3'e yükler ve metadata'yı PostgreSQL'e kaydeder.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class S3ScreenshotStorageAdapter implements ScreenshotStoragePort {

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final ScreenshotRepository screenshotRepository;

    @Value("${activitymonitor.storage.bucket-name:activitymonitor-screenshots}")
    private String bucketName;

    @Override
    public Screenshot uploadAndSave(byte[] encryptedData, byte[] nonce, byte[] authTag, UUID deviceId) {
        UUID screenshotId = UUID.randomUUID();
        String datePath = DateTimeFormatter.ofPattern("yyyy/MM/dd")
                .withZone(ZoneId.of("UTC"))
                .format(Instant.now());
        String s3Key = String.format("screenshots/%s/%s/%s.enc", deviceId, datePath, screenshotId);

        // S3'e yükle
        PutObjectRequest putRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(s3Key)
                .contentType("application/octet-stream")
                .build();

        s3Client.putObject(putRequest, RequestBody.fromBytes(encryptedData));
        log.debug("S3 yükleme tamamlandı: {}", s3Key);

        // PostgreSQL'e metadata kaydet (BUG FIX: önceden eksikti)
        ScreenshotEntity entity = ScreenshotEntity.builder()
                .id(screenshotId)
                .deviceId(deviceId)
                .capturedAt(Instant.now())
                .storagePath("s3://" + bucketName + "/" + s3Key)
                .sizeBytes(encryptedData.length)
                .nonce(nonce)
                .authTag(authTag)
                .build();

        ScreenshotEntity saved = screenshotRepository.save(entity);
        log.info("Screenshot metadata kaydedildi: id={}", saved.getId());

        return toDomain(saved);
    }

    @Override
    public List<Screenshot> findByDeviceAndTimeRange(UUID deviceId, Instant from, Instant to, int page, int size) {
        return screenshotRepository
                .findByDeviceIdAndCapturedAtBetweenOrderByCapturedAtDesc(
                        deviceId, from, to, PageRequest.of(page, size))
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Screenshot> findById(UUID id) {
        return screenshotRepository.findById(id).map(this::toDomain);
    }

    @Override
    public String generatePresignedUrl(String storagePath, int expiryMinutes) {
        // s3://bucket/key formatından key çıkar
        String s3Key = storagePath.replace("s3://" + bucketName + "/", "");

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(expiryMinutes))
                .getObjectRequest(GetObjectRequest.builder()
                        .bucket(bucketName)
                        .key(s3Key)
                        .build())
                .build();

        return s3Presigner.presignGetObject(presignRequest).url().toString();
    }

    private Screenshot toDomain(ScreenshotEntity entity) {
        return Screenshot.builder()
                .id(entity.getId())
                .deviceId(entity.getDeviceId())
                .capturedAt(entity.getCapturedAt())
                .storagePath(entity.getStoragePath())
                .sizeBytes(entity.getSizeBytes())
                .nonce(entity.getNonce())
                .authTag(entity.getAuthTag())
                .build();
    }
}
