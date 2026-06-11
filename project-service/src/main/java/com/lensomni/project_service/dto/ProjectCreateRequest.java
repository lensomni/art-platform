package com.lensomni.project_service.dto;

import lombok.Data;
import java.util.List;

@Data
public class ProjectCreateRequest {
    private String title;
    private String description;
    private List<String> imageUrls;
    private Boolean isAi;
}
