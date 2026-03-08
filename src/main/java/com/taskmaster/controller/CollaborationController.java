package com.taskmaster.controller;

import com.taskmaster.dto.request.CommentRequest;
import com.taskmaster.dto.response.ApiResponse;
import com.taskmaster.dto.response.AttachmentResponse;
import com.taskmaster.dto.response.CommentResponse;
import com.taskmaster.security.AuthUtil;
import com.taskmaster.service.AttachmentService;
import com.taskmaster.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/tasks/{taskId}")
@RequiredArgsConstructor
@Tag(name = "Comments & Attachments", description = "Task collaboration features")
public class CollaborationController {

    private final CommentService commentService;
    private final AttachmentService attachmentService;
    private final AuthUtil authUtil;

    // ==================== Comments ====================

    @PostMapping("/comments")
    @Operation(summary = "Add a comment to a task")
    public ResponseEntity<ApiResponse<CommentResponse>> addComment(
            @PathVariable Long taskId,
            @Valid @RequestBody CommentRequest request) {
        Long userId = authUtil.getCurrentUserId();
        CommentResponse response = commentService.addComment(userId, taskId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Comment added", response));
    }

    @GetMapping("/comments")
    @Operation(summary = "Get comments for a task")
    public ResponseEntity<ApiResponse<Page<CommentResponse>>> getComments(
            @PathVariable Long taskId,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<CommentResponse> response = commentService.getComments(taskId, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/comments/{commentId}")
    @Operation(summary = "Delete a comment (author only)")
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @PathVariable Long taskId,
            @PathVariable Long commentId) {
        Long userId = authUtil.getCurrentUserId();
        commentService.deleteComment(userId, commentId);
        return ResponseEntity.ok(ApiResponse.success("Comment deleted"));
    }

    // ==================== Attachments ====================

    @PostMapping(value = "/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload an attachment to a task")
    public ResponseEntity<ApiResponse<AttachmentResponse>> uploadAttachment(
            @PathVariable Long taskId,
            @RequestParam("file") MultipartFile file) {
        Long userId = authUtil.getCurrentUserId();
        AttachmentResponse response = attachmentService.uploadAttachment(userId, taskId, file);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Attachment uploaded", response));
    }

    @GetMapping("/attachments")
    @Operation(summary = "Get all attachments for a task")
    public ResponseEntity<ApiResponse<List<AttachmentResponse>>> getAttachments(
            @PathVariable Long taskId) {
        List<AttachmentResponse> response = attachmentService.getAttachments(taskId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/attachments/{attachmentId}/download")
    @Operation(summary = "Download an attachment")
    public ResponseEntity<Resource> downloadAttachment(
            @PathVariable Long taskId,
            @PathVariable Long attachmentId) {
        Resource resource = attachmentService.downloadAttachment(attachmentId);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    @DeleteMapping("/attachments/{attachmentId}")
    @Operation(summary = "Delete an attachment (uploader only)")
    public ResponseEntity<ApiResponse<Void>> deleteAttachment(
            @PathVariable Long taskId,
            @PathVariable Long attachmentId) {
        Long userId = authUtil.getCurrentUserId();
        attachmentService.deleteAttachment(userId, attachmentId);
        return ResponseEntity.ok(ApiResponse.success("Attachment deleted"));
    }
}
