package kz.kaspi.lab.uploader.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "file_metadata", indexes = {
        @Index(name = "idx_idempotency", columnList = "client_id, external_id", unique = true)
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FileMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String clientId;

    private String externalId;

    private String fileName;

    private String contentType;

    @Enumerated(EnumType.STRING)
    private FileStatus status;

    private String s3Path;

    private LocalDateTime createdAt;
}