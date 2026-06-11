package com.lensomni.media_service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiDetectionResult {

    @JsonProperty("is_ai")
    private boolean isAi;

    private double confidence;
}