package com.taskmaster.service;

import com.taskmaster.dto.request.CommentRequest;
import com.taskmaster.dto.response.CommentResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CommentService {

    CommentResponse addComment(Long userId, Long taskId, CommentRequest request);

    Page<CommentResponse> getComments(Long taskId, Pageable pageable);

    void deleteComment(Long userId, Long commentId);
}
