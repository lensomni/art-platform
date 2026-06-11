package com.lensomni.profile_service.service;

import com.lensomni.profile_service.dto.*;
import com.lensomni.profile_service.entity.*;
import com.lensomni.profile_service.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final ImageService imageService;

    public ProfileResponse getByAuthId(Long authId) {
        return toResponse(profileRepository
                .findByAuthIdAndIsActiveTrue(authId)
                .orElseThrow(() -> new RuntimeException("Профиль не найден")));
    }

    public ProfileResponse getByUsername(String username) {
        return toResponse(profileRepository
                .findByUsernameAndIsActiveTrue(username)
                .orElseThrow(() -> new RuntimeException("Профиль не найден")));
    }

    @Transactional
    public ProfileResponse updateProfile(Long authId,
                                         ProfileUpdateRequest request) {
        Profile profile = profileRepository
                .findByAuthIdAndIsActiveTrue(authId)
                .orElseThrow(() -> new RuntimeException("Профиль не найден"));

        if (request.getUsername() != null
                && !request.getUsername().equals(profile.getUsername())) {
            if (profileRepository.existsByUsername(request.getUsername())) {
                throw new IllegalArgumentException(
                        "Это имя пользователя уже занято");
            }
            profile.setUsername(request.getUsername());
        }

        if (request.getBio() != null) {
            profile.setBio(request.getBio());
        }

        profile.setLastActiveAt(LocalDateTime.now());
        return toResponse(profileRepository.save(profile));
    }

    @Transactional
    public ProfileResponse uploadAvatar(Long authId,
                                        MultipartFile file) throws IOException {
        Profile profile = profileRepository
                .findByAuthIdAndIsActiveTrue(authId)
                .orElseThrow(() -> new RuntimeException("Профиль не найден"));

        if (profile.getAvatarUrl() != null
                && !profile.getAvatarUrl().contains("default-avatar")) {
            imageService.deleteImageFromS3(profile.getAvatarUrl());
        }

        profile.setAvatarUrl(imageService.uploadImage(file));
        profile.setLastActiveAt(LocalDateTime.now());
        return toResponse(profileRepository.save(profile));
    }

    @Transactional
    public void subscribe(Long followerId, Long followingId) {
        if (followerId.equals(followingId)) {
            throw new IllegalArgumentException(
                    "Нельзя подписаться на самого себя");
        }
        if (subscriptionRepository
                .findByFollowerIdAndFollowingId(followerId, followingId)
                .isPresent()) return;

        subscriptionRepository.save(Subscription.builder()
                .followerId(followerId)
                .followingId(followingId)
                .createdAt(LocalDateTime.now())
                .build());
    }

    @Transactional
    public void unsubscribe(Long followerId, Long followingId) {
        subscriptionRepository
                .deleteByFollowerIdAndFollowingId(followerId, followingId);
    }

    private ProfileResponse toResponse(Profile profile) {
        return ProfileResponse.builder()
                .id(profile.getId())
                .authId(profile.getAuthId())
                .username(profile.getUsername())
                .bio(profile.getBio())
                .avatarUrl(profile.getAvatarUrl())
                .isVerified(profile.getIsVerified())
                .createdAt(profile.getCreatedAt())
                .followersCount(subscriptionRepository
                        .countByFollowingId(profile.getId()))
                .followingCount(subscriptionRepository
                        .countByFollowerId(profile.getId()))
                .build();
    }
}
