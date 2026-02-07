package kz.kaspi.lab.uploader.service;

import kz.kaspi.lab.uploader.model.FileMetadata;
import kz.kaspi.lab.uploader.model.FileStatus;
import kz.kaspi.lab.uploader.repository.FileMetadataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageService {

    private final FileMetadataRepository repository;

    @Async
    public void processFileUpload(Long fileId, MultipartFile file) {
        // Находим запись в БД
        FileMetadata metadata = repository.findById(fileId)
                .orElseThrow(() -> new RuntimeException("Файл не найден в БД"));

        try (InputStream inputStream = file.getInputStream()) {
            log.info("Начинаем загрузку файла: {}", metadata.getFileName());

            Thread.sleep(5000);

            String mockS3Path = "s3://my-bucket/uploads/" + metadata.getExternalId();

            metadata.setS3Path(mockS3Path);
            metadata.setStatus(FileStatus.SUCCESS);
            repository.save(metadata);

            log.info("Файл успешно загружен: {}", metadata.getFileName());

        } catch (Exception e) {
            log.error("Ошибка при загрузке файла: {}", e.getMessage());

            metadata.setStatus(FileStatus.ERROR);
            repository.save(metadata);
        }
    }
}