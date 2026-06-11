package com.lensomni.media_service.service;

import com.lensomni.media_service.dto.AiDetectionResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
@Slf4j
public class AiDetectionService {

    @Value("${ai-detection.enabled:false}")
    private boolean enabled;

    @Value("${ai-detection.url:http://localhost:8000}")
    private String detectionServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public AiDetectionResult detect(MultipartFile file) {
        if (!enabled) {
            log.info("AI detection stub. File: {}", file.getOriginalFilename());
            return AiDetectionResult.builder()
                    .isAi(false)
                    .confidence(0.0)
                    .build();
        }

        try {
            byte[] bytes = file.getBytes();

            // оборачиваем байты в ресурс с именем файла
            ByteArrayResource fileResource = new ByteArrayResource(bytes) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename();
                }
            };

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", fileResource);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            HttpEntity<MultiValueMap<String, Object>> requestEntity =
                    new HttpEntity<>(body, headers);

            ResponseEntity<AiDetectionResult> response = restTemplate.postForEntity(
                    detectionServiceUrl + "/detect",
                    requestEntity,
                    AiDetectionResult.class
            );

            AiDetectionResult result = response.getBody();
            if (result == null) {
                log.warn("AI detection вернул пустой ответ для файла: {}",
                        file.getOriginalFilename());
                return fallback();
            }

            log.info("AI detection: файл={}, isAi={}, confidence={}",
                    file.getOriginalFilename(), result.isAi(), result.getConfidence());

            return result;

        } catch (IOException e) {
            log.error("Ошибка чтения файла {}: {}", file.getOriginalFilename(), e.getMessage());
            return fallback();
        } catch (Exception e) {
            log.error("Ошибка вызова ai-detection-service для файла {}: {}",
                    file.getOriginalFilename(), e.getMessage());
            return fallback();
        }
    }

    private AiDetectionResult fallback() {
        return AiDetectionResult.builder()
                .isAi(false)
                .confidence(0.0)
                .build();
    }
}
