package com.taskmaster.service.impl;

import com.taskmaster.dto.request.CommentRequest;
import com.taskmaster.dto.response.CommentResponse;
import com.taskmaster.entity.Comment;
import com.taskmaster.entity.Task;
import com.taskmaster.entity.User;
import com.taskmaster.enums.NotificationType;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.exception.UnauthorizedException;
import com.taskmaster.repository.CommentRepository;
import com.taskmaster.repository.TaskRepository;
import com.taskmaster.repository.UserRepository;
import com.taskmaster.service.CommentService;
import com.taskmaster.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public CommentResponse addComment(Long userId, Long taskId, CommentRequest request) {
        User author = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        Comment comment = Comment.builder()
                .content(request.getContent())
                .task(task)
                .author(author)
                .build();

        comment = commentRepository.save(comment);

        // Notify task assignee and creator about the new comment
        if (task.getAssignee() != null && !task.getAssignee().getId().equals(userId)) {
            notificationService.sendNotification(
                    task.getAssignee(),
                    author.getUsername() + " commented on task: " + task.getTitle(),
                    NotificationType.TASK_COMMENTED,
                    task
            );
        }
        if (!task.getCreator().getId().equals(userId) &&
                (task.getAssignee() == null || !task.getCreator().getId().equals(task.getAssignee().getId()))) {
            notificationService.sendNotification(
                    task.getCreator(),
                    author.getUsername() + " commented on task: " + task.getTitle(),
                    NotificationType.TASK_COMMENTED,
                    task
            );
        }

        return mapToCommentResponse(comment);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CommentResponse> getComments(Long taskId, Pageable pageable) {
        return commentRepository.findByTaskIdOrderByCreatedAtDesc(taskId, pageable)
                .map(this::mapToCommentResponse);
    }

    @Override
    @Transactional
    public void deleteComment(Long userId, Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));

        if (!comment.getAuthor().getId().equals(userId)) {
            throw new UnauthorizedException("You can only delete your own comments");
        }

        commentRepository.delete(comment);
    }

    private CommentResponse mapToCommentResponse(Comment comment) {
        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .author(AuthServiceImpl.mapToUserResponse(comment.getAuthor()))
                .createdAt(comment.getCreatedAt())
                .build();
    }
}
