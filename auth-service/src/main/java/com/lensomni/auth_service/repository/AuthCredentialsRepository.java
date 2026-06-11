package com.lensomni.auth_service.repository;

import com.lensomni.auth_service.entity.AuthCredentials;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AuthCredentialsRepository extends JpaRepository<AuthCredentials, Long> {
    Optional<AuthCredentials> findByEmailAndIsActiveTrue(String email);
    boolean existsByEmail(String email);
}
