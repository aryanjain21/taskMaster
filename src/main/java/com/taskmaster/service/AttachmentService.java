package com.taskmaster.service;

import com.taskmaster.dto.response.AttachmentResponse;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AttachmentService {

    AttachmentResponse uploadAttachment(Long userId, Long taskId, MultipartFile file);

    List<AttachmentResponse> getAttachments(Long taskId);

    Resource downloadAttachment(Long attachmentId);

    void deleteAttachment(Long userId, Long attachmentId);
}
