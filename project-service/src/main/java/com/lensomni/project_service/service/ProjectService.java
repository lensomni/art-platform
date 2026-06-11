package com.lensomni.project_service.service;

import com.lensomni.project_service.dto.*;
import com.lensomni.project_service.entity.*;
import com.lensomni.project_service.exception.AccessDeniedException;
import com.lensomni.project_service.exception.NotFoundException;
import com.lensomni.project_service.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final DigitalProjectRepository projectRepository;
    private final ProjectImageRepository imageRepository;
    private final LikeRepository likeRepository;
    private final CommentRepository commentRepository;

    @Transactional
    public DigitalProject createProject(Long creatorId, ProjectCreateRequest request) {
        if (request.getImageUrls() == null || request.getImageUrls().isEmpty()) {
            throw new IllegalArgumentException("Проект должен содержать хотя бы одно изображение");
        }
        if (request.getImageUrls().size() > 20) {
            throw new IllegalArgumentException("Максимальное количество изображений — 20");
        }

        DigitalProject project = DigitalProject.builder()
                .creatorId(creatorId)
                .title(request.getTitle())
                .description(request.getDescription())
                .isAi(request.getIsAi() != null && request.getIsAi())
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .build();

        for (int i = 0; i < request.getImageUrls().size(); i++) {
            ProjectImage image = ProjectImage.builder()
                    .project(project)
                    .imageUrl(request.getImageUrls().get(i))
                    .imageOrder((short) i)
                    .build();
            project.getImages().add(image);
        }

        return projectRepository.save(project);
    }

    public DigitalProject getProject(Long id, Long currentUserId) {
        DigitalProject project = projectRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new NotFoundException("Проект не найден"));
        return enrich(project, currentUserId);
    }

    public List<DigitalProject> getProjectsByCreator(Long creatorId, Long currentUserId) {
        return projectRepository
                .findByCreatorIdAndIsActiveTrueOrderByCreatedAtDesc(creatorId)
                .stream()
                .map(p -> enrich(p, currentUserId))
                .toList();
    }

    public List<DigitalProject> getAllProjects(Long currentUserId) {
        return projectRepository.findAllActive()
                .stream()
                .map(p -> enrich(p, currentUserId))
                .toList();
    }

    @Transactional
    public DigitalProject updateProject(Long id, Long currentUserId,
                                        ProjectUpdateRequest request) {
        DigitalProject project = projectRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new NotFoundException("Проект не найден"));

        if (!project.getCreatorId().equals(currentUserId)) {
            throw new AccessDeniedException("Нет доступа к редактированию этого проекта");
        }

        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            project.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            project.setDescription(request.getDescription());
        }
        project.setUpdatedAt(LocalDateTime.now());

        return projectRepository.save(project);
    }

    @Transactional
    public void deactivateProject(Long id, Long currentUserId) {
        DigitalProject project = projectRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new NotFoundException("Проект не найден"));

        if (!project.getCreatorId().equals(currentUserId)) {
            throw new AccessDeniedException("Нет доступа");
        }

        project.setIsActive(false);
        project.setUpdatedAt(LocalDateTime.now());
        projectRepository.save(project);
    }

    @Transactional
    public void addLike(Long projectId, Long userId) {
        projectRepository.findByIdAndIsActiveTrue(projectId)
                .orElseThrow(() -> new NotFoundException("Проект не найден"));

        if (likeRepository.findByProjectIdAndUserId(projectId, userId).isPresent()) return;

        likeRepository.save(Like.builder()
                .projectId(projectId)
                .userId(userId)
                .build());
    }

    @Transactional
    public void removeLike(Long projectId, Long userId) {
        likeRepository.deleteByProjectIdAndUserId(projectId, userId);
    }

    @Transactional
    public Comment addComment(Long projectId, Long userId, CommentRequest request) {
        projectRepository.findByIdAndIsActiveTrue(projectId)
                .orElseThrow(() -> new NotFoundException("Проект не найден"));

        if (request.getContent() == null || request.getContent().isBlank()) {
            throw new IllegalArgumentException("Текст комментария не может быть пустым");
        }

        return commentRepository.save(Comment.builder()
                .projectId(projectId)
                .userId(userId)
                .content(request.getContent().trim())
                .isEdited(false)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .build());
    }

    @Transactional
    public void deleteComment(Long commentId, Long userId) {
        Comment comment = commentRepository.findByIdAndIsActiveTrue(commentId)
                .orElseThrow(() -> new NotFoundException("Комментарий не найден"));

        if (!comment.getUserId().equals(userId)) {
            throw new AccessDeniedException("Нет доступа к удалению этого комментария");
        }

        comment.setIsActive(false);
        comment.setUpdatedAt(LocalDateTime.now());
        commentRepository.save(comment);
    }

    public List<Comment> getComments(Long projectId) {
        projectRepository.findByIdAndIsActiveTrue(projectId)
                .orElseThrow(() -> new NotFoundException("Проект не найден"));
        return commentRepository.findByProjectIdAndIsActiveTrueOrderByCreatedAtDesc(projectId);
    }

    private DigitalProject enrich(DigitalProject project, Long currentUserId) {
        project.setLikesCount((int) likeRepository.countByProjectId(project.getId()));
        if (currentUserId != null) {
            project.setLiked(
                    likeRepository.findByProjectIdAndUserId(
                            project.getId(), currentUserId).isPresent()
            );
        }
        return project;
    }
}
