package com.lensomni.media_service.controller;

import com.lensomni.media_service.dto.AiDetectionResult;
import com.lensomni.media_service.dto.MediaUploadResponse;
import com.lensomni.media_service.service.AiDetectionService;
import com.lensomni.media_service.service.ProjectValidationService;
import com.lensomni.media_service.service.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/media")
@RequiredArgsConstructor
public class MediaController {

    private final StorageService storageService;
    private final AiDetectionService aiDetectionService;
    private final ProjectValidationService validationService;

    @PostMapping("/projects/upload")
    public ResponseEntity<MediaUploadResponse> uploadProjectImages(
            @RequestParam("images") List<MultipartFile> images,
            @RequestParam String title,
            @RequestParam(required = false) String description) throws IOException {

        validationService.validateFiles(images);
        validationService.validateProjectText(title, description);

        List<String> urls = new ArrayList<>();
        boolean isAi = false;
        double maxConfidence = 0.0;

        for (MultipartFile image : images) {
            String url = storageService.uploadProjectImage(image);
            urls.add(url);

            AiDetectionResult result = aiDetectionService.detect(image);
            if (result.isAi()) isAi = true;
            if (result.getConfidence() > maxConfidence) maxConfidence = result.getConfidence();
        }

        return ResponseEntity.ok(MediaUploadResponse.builder()
                .imageUrls(urls)
                .isAi(isAi)
                .confidence(maxConfidence)
                .build());
    }

    @PostMapping("/avatars/upload")
    public ResponseEntity<String> uploadAvatar(
            @RequestParam("file") MultipartFile file) throws IOException {
        validationService.validateFiles(List.of(file));
        return ResponseEntity.ok(storageService.uploadAvatar(file));
    }

    @DeleteMapping("/projects")
    public ResponseEntity<Void> deleteProjectImage(@RequestParam("url") String fileUrl) {
        storageService.deleteProjectImage(fileUrl);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/avatars")
    public ResponseEntity<Void> deleteAvatar(@RequestParam("url") String fileUrl) {
        storageService.deleteAvatar(fileUrl);
        return ResponseEntity.noContent().build();
    }
}
