package com.lensomni.profile_service.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VerificationApprovedEvent {
    private Long userId;
    private String email;
}
