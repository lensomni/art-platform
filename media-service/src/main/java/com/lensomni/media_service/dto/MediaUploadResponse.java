package com.lensomni.media_service.dto;
import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MediaUploadResponse {
    private List<String> imageUrls;
    private boolean isAi;
    private double confidence;
}
