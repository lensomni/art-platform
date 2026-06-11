package com.lensomni.project_service.controller;

import com.lensomni.project_service.dto.*;
import com.lensomni.project_service.entity.Comment;
import com.lensomni.project_service.entity.DigitalProject;
import com.lensomni.project_service.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    public ResponseEntity<DigitalProject> create(
            @AuthenticationPrincipal Long userId,
            @RequestBody ProjectCreateRequest request) {
        return ResponseEntity.ok(projectService.createProject(userId, request));
    }

    @GetMapping("/all")
    public ResponseEntity<List<DigitalProject>> getAll(
            @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(projectService.getAllProjects(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DigitalProject> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(projectService.getProject(id, userId));
    }

    @GetMapping("/by-creator/{creatorId}")
    public ResponseEntity<List<DigitalProject>> getByCreator(
            @PathVariable Long creatorId,
            @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(projectService.getProjectsByCreator(creatorId, userId));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DigitalProject> update(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId,
            @RequestBody ProjectUpdateRequest request) {
        return ResponseEntity.ok(projectService.updateProject(id, userId, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId) {
        projectService.deactivateProject(id, userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<Void> addLike(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId) {
        projectService.addLike(id, userId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/like")
    public ResponseEntity<Void> removeLike(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId) {
        projectService.removeLike(id, userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<Comment> addComment(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId,
            @RequestBody CommentRequest request) {
        return ResponseEntity.ok(projectService.addComment(id, userId, request));
    }

    @GetMapping("/{id}/comments")
    public ResponseEntity<List<Comment>> getComments(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getComments(id));
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable Long commentId,
            @AuthenticationPrincipal Long userId) {
        projectService.deleteComment(commentId, userId);
        return ResponseEntity.noContent().build();
    }
}
