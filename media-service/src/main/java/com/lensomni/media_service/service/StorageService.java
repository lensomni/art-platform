package com.lensomni.media_service.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StorageService {

    private final S3Client s3Client;

    @Value("${minio.bucket.projects}")
    private String projectsBucket;

    @Value("${minio.bucket.avatars}")
    private String avatarsBucket;

    @Value("${minio.endpoint}")
    private String endpoint;

    public String uploadProjectImage(MultipartFile file) throws IOException {
        return upload(file, projectsBucket);
    }

    public String uploadAvatar(MultipartFile file) throws IOException {
        return upload(file, avatarsBucket);
    }

    public void deleteProjectImage(String fileUrl) {
        deleteFile(fileUrl, projectsBucket);
    }

    public void deleteAvatar(String fileUrl) {
        deleteFile(fileUrl, avatarsBucket);
    }

    private String upload(MultipartFile file, String bucket) throws IOException {
        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucket)
                        .key(fileName)
                        .contentType(file.getContentType())
                        .build(),
                RequestBody.fromBytes(file.getBytes())
        );
        String url = endpoint + "/" + bucket + "/" + fileName;
        return url.replace("minio:9000", "localhost:9000");
    }

    private void deleteFile(String fileUrl, String bucket) {
        String key = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
        s3Client.deleteObject(DeleteObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build());
    }
}
