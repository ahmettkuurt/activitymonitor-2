package com.activitymonitor.api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.net.URI;

/**
 * AWS S3 / MinIO istemci konfigürasyonu.
 * MinIO için custom endpoint URL desteklenir.
 */
@Configuration
public class S3Config {

    @Value("${activitymonitor.storage.endpoint:}")
    private String endpointUrl;

    @Value("${activitymonitor.storage.region:us-east-1}")
    private String region;

    @Value("${activitymonitor.storage.access-key:minioadmin}")
    private String accessKey;

    @Value("${activitymonitor.storage.secret-key:minioadmin}")
    private String secretKey;

    @Bean
    public S3Client s3Client() {
        var builder = S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)));

        if (!endpointUrl.isEmpty()) {
            builder.endpointOverride(URI.create(endpointUrl))
                   .forcePathStyle(true);  // MinIO için gerekli
        }

        return builder.build();
    }

    @Bean
    public S3Presigner s3Presigner() {
        var builder = S3Presigner.builder()
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)));

        if (!endpointUrl.isEmpty()) {
            builder.endpointOverride(URI.create(endpointUrl));
        }

        return builder.build();
    }
}
