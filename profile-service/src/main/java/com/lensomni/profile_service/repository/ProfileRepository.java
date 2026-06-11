package com.lensomni.profile_service.repository;

import com.lensomni.profile_service.entity.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
    Optional<Profile> findByAuthIdAndIsActiveTrue(Long authId);
    Optional<Profile> findByUsernameAndIsActiveTrue(String username);
    boolean existsByUsername(String username);
}
