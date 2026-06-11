package com.lensomni.project_service.repository;

import com.lensomni.project_service.entity.ProjectImage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProjectImageRepository extends JpaRepository<ProjectImage, Long> {
    List<ProjectImage> findByProjectIdOrderByImageOrder(Long projectId);
    int countByProjectId(Long projectId);
}
