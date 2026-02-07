package kz.kaspi.lab.uploader.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileProducerService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private static final String TOPIC = "file-uploads";

    public void sendUploadEvent(Long fileId) {
        log.info("Отправка события в Kafka для файла ID: {}", fileId);

        kafkaTemplate.send(TOPIC, String.valueOf(fileId));
    }
}