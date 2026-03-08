package com.taskmaster.service;

import com.taskmaster.dto.response.NotificationResponse;
import com.taskmaster.entity.Task;
import com.taskmaster.entity.User;
import com.taskmaster.enums.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NotificationService {

    void sendNotification(User recipient, String message, NotificationType type, Task task);

    Page<NotificationResponse> getNotifications(Long userId, Pageable pageable);

    long getUnreadCount(Long userId);

    void markAsRead(Long userId, Long notificationId);

    void markAllAsRead(Long userId);
}
