package com.taskmaster.service;

import com.taskmaster.dto.request.TaskRequest;
import com.taskmaster.dto.response.TaskResponse;
import com.taskmaster.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TaskService {

    TaskResponse createTask(Long userId, TaskRequest request);

    TaskResponse getTask(Long taskId);

    TaskResponse updateTask(Long userId, Long taskId, TaskRequest request);

    void deleteTask(Long userId, Long taskId);

    TaskResponse assignTask(Long userId, Long taskId, Long assigneeId);

    TaskResponse updateTaskStatus(Long userId, Long taskId, TaskStatus status);

    Page<TaskResponse> getMyTasks(Long userId, TaskStatus status, String query, Pageable pageable);

    Page<TaskResponse> getTeamTasks(Long userId, Long teamId, TaskStatus status,
                                     String query, Pageable pageable);
}
