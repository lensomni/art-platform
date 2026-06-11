package com.lensomni.profile_service.dto;

import lombok.Data;

@Data
public class ProfileUpdateRequest {
    private String username;
    private String bio;
}