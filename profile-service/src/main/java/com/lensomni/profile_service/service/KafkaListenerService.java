package com.lensomni.profile_service.service;

import com.lensomni.profile_service.dto.UserRegisteredEvent;
import com.lensomni.profile_service.dto.VerificationApprovedEvent;
import com.lensomni.profile_service.entity.Profile;
import com.lensomni.profile_service.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaListenerService {

    private final ProfileRepository profileRepository;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "user-registered", groupId = "profile-group")
    @Transactional
    public void onUserRegistered(String eventJson) {
        try {
            UserRegisteredEvent event = objectMapper.readValue(eventJson, UserRegisteredEvent.class);
            log.info("Событие регистрации: userId={}, email={}", event.getUserId(), event.getEmail());

            if (profileRepository.findByAuthIdAndIsActiveTrue(event.getUserId()).isPresent()) {
                log.warn("Профиль для userId={} уже существует", event.getUserId());
                return;
            }

            String base = event.getEmail().split("@")[0];
            String username = generateUniqueUsername(base);

            profileRepository.save(Profile.builder()
                    .authId(event.getUserId())
                    .username(username)
                    .isVerified(false)
                    .isActive(true)
                    .createdAt(LocalDateTime.now())
                    .lastActiveAt(LocalDateTime.now())
                    .build());

            log.info("Профиль создан: username={}", username);
        } catch (Exception e) {
            log.error("Ошибка обработки события регистрации: {}", eventJson, e);
        }
    }

    @KafkaListener(topics = "account-verification-approved", groupId = "profile-group")
    @Transactional
    public void onVerificationApproved(String eventJson) {
        try {
            VerificationApprovedEvent event = objectMapper.readValue(eventJson, VerificationApprovedEvent.class);
            log.info("Верификация одобрена: userId={}", event.getUserId());

            profileRepository.findByAuthIdAndIsActiveTrue(event.getUserId())
                    .ifPresent(profile -> {
                        profile.setIsVerified(true);
                        profileRepository.save(profile);
                        log.info("Профиль верифицирован: username={}", profile.getUsername());
                    });
        } catch (Exception e) {
            log.error("Ошибка обработки события верификации: {}", eventJson, e);
        }
    }

    private String generateUniqueUsername(String base) {
        String candidate = base;
        int suffix = 1;
        while (profileRepository.existsByUsername(candidate)) {
            candidate = base + suffix++;
        }
        return candidate;
    }
}