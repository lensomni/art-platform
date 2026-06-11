package com.lensomni.project_service.repository;

import com.lensomni.project_service.entity.DigitalProject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface DigitalProjectRepository extends JpaRepository<DigitalProject, Long> {

    List<DigitalProject> findByCreatorIdAndIsActiveTrueOrderByCreatedAtDesc(Long creatorId);

    @Query("SELECT p FROM DigitalProject p WHERE p.isActive = true ORDER BY p.createdAt DESC")
    List<DigitalProject> findAllActive();

    Optional<DigitalProject> findByIdAndIsActiveTrue(Long id);
}
