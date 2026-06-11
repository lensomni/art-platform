package com.lensomni.profile_service.controller;

import com.lensomni.profile_service.dto.*;
import com.lensomni.profile_service.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@RestController
@RequestMapping("/profiles")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping("/me")
    public ResponseEntity<ProfileResponse> getMyProfile(
            @AuthenticationPrincipal Long authId) {
        return ResponseEntity.ok(profileService.getByAuthId(authId));
    }

    @PutMapping("/me")
    public ResponseEntity<ProfileResponse> updateProfile(
            @AuthenticationPrincipal Long authId,
            @RequestBody ProfileUpdateRequest request) {
        return ResponseEntity.ok(profileService.updateProfile(authId, request));
    }

    @PostMapping("/me/avatar")
    public ResponseEntity<ProfileResponse> uploadAvatar(
            @AuthenticationPrincipal Long authId,
            @RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.ok(profileService.uploadAvatar(authId, file));
    }

    @GetMapping("/by-username/{username}")
    public ResponseEntity<ProfileResponse> getByUsername(
            @PathVariable String username) {
        return ResponseEntity.ok(profileService.getByUsername(username));
    }

    @GetMapping("/by-auth-id/{authId}")
    public ResponseEntity<ProfileResponse> getByAuthId(
            @PathVariable Long authId) {
        return ResponseEntity.ok(profileService.getByAuthId(authId));
    }

    @PostMapping("/subscribe/{followingId}")
    public ResponseEntity<Void> subscribe(
            @AuthenticationPrincipal Long authId,
            @PathVariable Long followingId) {
        profileService.subscribe(authId, followingId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/subscribe/{followingId}")
    public ResponseEntity<Void> unsubscribe(
            @AuthenticationPrincipal Long authId,
            @PathVariable Long followingId) {
        profileService.unsubscribe(authId, followingId);
        return ResponseEntity.noContent().build();
    }
}
