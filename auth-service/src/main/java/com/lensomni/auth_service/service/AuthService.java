package com.lensomni.auth_service.service;

import com.lensomni.auth_service.dto.*;
import com.lensomni.auth_service.entity.*;
import com.lensomni.auth_service.repository.*;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Date;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthCredentialsRepository credentialsRepository;
    private final RoleRepository roleRepository;
    private final VerificationRequestRepository verificationRepository;
    private final PasswordEncoder passwordEncoder;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${jwt.secret}")
    private String secret;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("=== НАЧАЛО РЕГИСТРАЦИИ ===");
        log.info("Email: {}", request.getEmail());

        try {
            if (credentialsRepository.existsByEmail(request.getEmail())) {
                log.warn("Пользователь с email {} уже существует", request.getEmail());
                throw new IllegalArgumentException("Пользователь с таким email уже существует");
            }

            Role role = roleRepository.findByName("USER")
                    .orElseThrow(() -> {
                        log.error("Роль USER не найдена в базе!");
                        return new RuntimeException("Роль USER не найдена");
                    });

            log.info("Роль найдена: id={}, name={}", role.getId(), role.getName());

            AuthCredentials credentials = AuthCredentials.builder()
                    .email(request.getEmail())
                    .passwordHash(passwordEncoder.encode(request.getPassword()))
                    .role(role)
                    .isActive(true)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            AuthCredentials saved = credentialsRepository.save(credentials);
            log.info("Пользователь успешно сохранён в БД. ID = {}", saved.getId());
            kafkaTemplate.send("user-registered",
                    new UserRegisteredEvent(saved.getId(), saved.getEmail(),
                            role.getName()));
             log.info("Событие user-registered отправлено в Kafka");

            String token = generateToken(saved);
            log.info("JWT токен успешно сгенерирован");

            log.info("=== РЕГИСТРАЦИЯ УСПЕШНО ЗАВЕРШЕНА ===");
            return new AuthResponse(token, saved.getId(), saved.getEmail(), role.getName());

        } catch (Exception e) {
            log.error("ОШИБКА ПРИ РЕГИСТРАЦИИ: {}", e.getMessage(), e);
            throw e;
        }
    }

    public AuthResponse login(LoginRequest request) {
        AuthCredentials credentials = credentialsRepository
                .findByEmailAndIsActiveTrue(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Неверный адрес электронной почты или пароль"));

        if (!passwordEncoder.matches(request.getPassword(),
                credentials.getPasswordHash())) {
            throw new IllegalArgumentException(
                    "Неверный адрес электронной почты или пароль");
        }

        return new AuthResponse(
                generateToken(credentials),
                credentials.getId(),
                credentials.getEmail(),
                credentials.getRole().getName()
        );
    }

    @Transactional
    public void requestVerification(Long userId) {
        AuthCredentials credentials = credentialsRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        VerificationRequest request = VerificationRequest.builder()
                .user(credentials)
                .status("APPROVED")
                .submittedAt(LocalDateTime.now())
                .reviewedAt(LocalDateTime.now())
                .reviewedBy(1L)
                .build();

        verificationRepository.save(request);

        kafkaTemplate.send("account-verification-approved",
                new VerificationApprovedEvent(userId, credentials.getEmail()));
    }

    private String generateToken(AuthCredentials credentials) {
        return Jwts.builder()
                .setSubject(String.valueOf(credentials.getId()))
                .claim("email", credentials.getEmail())
                .claim("role", credentials.getRole().getName())
                .setIssuedAt(new Date())
                .setExpiration(
                        new Date(System.currentTimeMillis() + 86400000L))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes()))
                .compact();
    }
}
