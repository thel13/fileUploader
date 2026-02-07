package kz.kaspi.lab.uploader.service;

import kz.kaspi.lab.uploader.model.FileMetadata;
import kz.kaspi.lab.uploader.model.FileStatus;
import kz.kaspi.lab.uploader.repository.FileMetadataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileConsumerService {

    private final FileMetadataRepository repository;

    @KafkaListener(topics = "file-uploads", groupId = "file-uploader-group")
    public void consume(String fileIdStr) {
        Long fileId = Long.valueOf(fileIdStr);
        log.info("Kafka Consumer получил задачу на загрузку файла ID: {}", fileId);

        repository.findById(fileId).ifPresent(metadata -> {
            try {
                Thread.sleep(3000);

                metadata.setStatus(FileStatus.SUCCESS);
                metadata.setS3Path("s3://kaspi-bucket/files/" + metadata.getExternalId());
                repository.save(metadata);

                log.info("Файл ID {} успешно обработан и сохранен в S3", fileId);
            } catch (Exception e) {
                log.error("Ошибка при обработке файла ID {}: {}", fileId, e.getMessage());
                metadata.setStatus(FileStatus.ERROR);
                repository.save(metadata);
            }
        });
    }
}