package com.example.supportticketapi.storage;

import com.example.supportticketapi.config.StorageProperties;
import com.example.supportticketapi.enums.AttachmentStorageProvider;
import com.example.supportticketapi.exception.BusinessException;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "FILESYSTEM", matchIfMissing = true)
public class FileSystemAttachmentStorageService implements AttachmentStorageService {

    private final StorageProperties storageProperties;

    @PostConstruct
    public void ensureStorageFolder() throws IOException {
        Files.createDirectories(getRootPath());
    }

    @Override
    public StoredAttachment store(String ticketReferenceCode, MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("O arquivo enviado está vazio.");
        }

        String originalFileName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "attachment.bin";
        String sanitizedOriginal = Path.of(originalFileName).getFileName().toString();
        String storedFileName = ticketReferenceCode + "-" + UUID.randomUUID() + "-" + sanitizedOriginal;
        Path targetPath = getRootPath().resolve(storedFileName);

        try {
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            throw new BusinessException("Não foi possível armazenar o anexo.");
        }

        return new StoredAttachment(
                sanitizedOriginal,
                storedFileName,
                file.getContentType(),
                file.getSize(),
                targetPath.toString(),
                provider(),
                null
        );
    }

    @Override
    public Resource loadAsResource(String storagePath, String storageBucket) {
        Resource resource = new FileSystemResource(storagePath);
        if (!resource.exists()) {
            throw new BusinessException("O arquivo solicitado não foi encontrado no armazenamento.");
        }
        return resource;
    }

    @Override
    public AttachmentStorageProvider provider() {
        return AttachmentStorageProvider.FILESYSTEM;
    }

    @Override
    public Health health() {
        try {
            Path rootPath = getRootPath();
            Files.createDirectories(rootPath);
            return Health.up()
                    .withDetail("provider", provider().name())
                    .withDetail("root", rootPath.toString())
                    .build();
        } catch (IOException exception) {
            return Health.down(exception)
                    .withDetail("provider", provider().name())
                    .build();
        }
    }

    private Path getRootPath() {
        return Paths.get(storageProperties.attachmentsRoot()).toAbsolutePath().normalize();
    }
}
