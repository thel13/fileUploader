package kz.kaspi.lab.uploader.controller;

import kz.kaspi.lab.uploader.model.FileMetadata;
import kz.kaspi.lab.uploader.model.FileStatus;
import kz.kaspi.lab.uploader.repository.FileMetadataRepository;
import kz.kaspi.lab.uploader.service.FileProducerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FileController {

    private final FileMetadataRepository repository;
    private final FileProducerService producerService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("clientId") String clientId,
            @RequestParam("externalId") String externalId
    ) {
        var existingFile = repository.findByClientIdAndExternalId(clientId, externalId);
        if (existingFile.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Файл с таким ID уже обрабатывается или загружен");
        }

        FileMetadata metadata = FileMetadata.builder()
                .clientId(clientId)
                .externalId(externalId)
                .fileName(file.getOriginalFilename())
                .contentType(file.getContentType())
                .status(FileStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        FileMetadata savedMetadata = repository.save(metadata);

        producerService.sendUploadEvent(savedMetadata.getId());

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body("Файл принят в обработку. ID: " + savedMetadata.getId());
    }
}