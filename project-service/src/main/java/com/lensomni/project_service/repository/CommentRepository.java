package com.lensomni.project_service.repository;

import com.lensomni.project_service.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByProjectIdAndIsActiveTrueOrderByCreatedAtDesc(Long projectId);
    Optional<Comment> findByIdAndIsActiveTrue(Long id);
}
