package com.lensomni.profile_service.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileResponse {
    private Long id;
    private Long authId;
    private String username;
    private String bio;
    private String avatarUrl;
    private Boolean isVerified;
    private LocalDateTime createdAt;
    private long followersCount;
    private long followingCount;
}