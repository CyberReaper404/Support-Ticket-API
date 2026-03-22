package com.example.supportticketapi.storage;

import com.example.supportticketapi.config.StorageProperties;
import com.example.supportticketapi.enums.AttachmentStorageProvider;
import com.example.supportticketapi.exception.BusinessException;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.S3ClientBuilder;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "S3")
public class S3AttachmentStorageService implements AttachmentStorageService {

    private final StorageProperties storageProperties;


    @Override
    public StoredAttachment store(String ticketReferenceCode, MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("O arquivo enviado está vazio.");
        }

        String originalFileName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "attachment.bin";
        String sanitizedOriginal = java.nio.file.Path.of(originalFileName).getFileName().toString();
        String key = ticketReferenceCode + "/" + UUID.randomUUID() + "-" + sanitizedOriginal;

        try (S3Client client = buildClient()) {
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(requiredBucket())
                    .key(key)
                    .contentType(file.getContentType())
                    .build();
            client.putObject(request, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));
        } catch (IOException | S3Exception exception) {
            throw new BusinessException("Não foi possível armazenar o anexo em storage externo.");
        }

        return new StoredAttachment(
                sanitizedOriginal,
                key,
                file.getContentType(),
                file.getSize(),
                key,
                provider(),
                requiredBucket()
        );
    }

    @Override
    public Resource loadAsResource(String storagePath, String storageBucket) {
        try (S3Client client = buildClient()) {
            ResponseBytes<GetObjectResponse> object = client.getObjectAsBytes(GetObjectRequest.builder()
                    .bucket(StringUtils.hasText(storageBucket) ? storageBucket : requiredBucket())
                    .key(storagePath)
                    .build());
            return new ByteArrayResource(object.asByteArray());
        } catch (S3Exception exception) {
            throw new BusinessException("O arquivo solicitado não foi encontrado no armazenamento externo.");
        }
    }

    @Override
    public AttachmentStorageProvider provider() {
        return AttachmentStorageProvider.S3;
    }

    @Override
    public Health health() {
        try (S3Client client = buildClient()) {
            client.headBucket(HeadBucketRequest.builder().bucket(requiredBucket()).build());
            return Health.up()
                    .withDetail("provider", provider().name())
                    .withDetail("bucket", requiredBucket())
                    .build();
        } catch (Exception exception) {
            return Health.down(exception)
                    .withDetail("provider", provider().name())
                    .withDetail("bucket", requiredBucket())
                    .build();
        }
    }

    private S3Client buildClient() {
        S3ClientBuilder builder = S3Client.builder()
                .region(Region.of(StringUtils.hasText(storageProperties.region()) ? storageProperties.region() : "us-east-1"))
                .forcePathStyle(storageProperties.pathStyleAccess());

        if (StringUtils.hasText(storageProperties.endpoint())) {
            try {
                builder.endpointOverride(new URI(storageProperties.endpoint()));
            } catch (URISyntaxException exception) {
                throw new BusinessException("O endpoint do storage externo é inválido.");
            }
        }

        if (StringUtils.hasText(storageProperties.accessKey()) && StringUtils.hasText(storageProperties.secretKey())) {
            builder.credentialsProvider(StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(storageProperties.accessKey(), storageProperties.secretKey())
            ));
        } else {
            builder.credentialsProvider(DefaultCredentialsProvider.builder().build());
        }

        return builder.build();
    }

    private String requiredBucket() {
        if (!StringUtils.hasText(storageProperties.bucket())) {
            throw new BusinessException("O bucket do storage externo não foi configurado.");
        }
        return storageProperties.bucket();
    }
}
