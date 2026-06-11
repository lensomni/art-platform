package com.lensomni.auth_service.repository;

import com.lensomni.auth_service.entity.VerificationRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VerificationRequestRepository
        extends JpaRepository<VerificationRequest, Long> {
}
