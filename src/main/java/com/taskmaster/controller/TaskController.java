package com.taskmaster.controller;

import com.taskmaster.dto.request.TaskRequest;
import com.taskmaster.dto.response.ApiResponse;
import com.taskmaster.dto.response.TaskResponse;
import com.taskmaster.enums.TaskStatus;
import com.taskmaster.security.AuthUtil;
import com.taskmaster.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks", description = "Task management operations")
public class TaskController {

    private final TaskService taskService;
    private final AuthUtil authUtil;

    @PostMapping
    @Operation(summary = "Create a new task")
    public ResponseEntity<ApiResponse<TaskResponse>> createTask(
            @Valid @RequestBody TaskRequest request) {
        Long userId = authUtil.getCurrentUserId();
        TaskResponse response = taskService.createTask(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Task created", response));
    }

    @GetMapping("/{taskId}")
    @Operation(summary = "Get task by ID")
    public ResponseEntity<ApiResponse<TaskResponse>> getTask(@PathVariable Long taskId) {
        TaskResponse response = taskService.getTask(taskId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{taskId}")
    @Operation(summary = "Update a task")
    public ResponseEntity<ApiResponse<TaskResponse>> updateTask(
            @PathVariable Long taskId,
            @Valid @RequestBody TaskRequest request) {
        Long userId = authUtil.getCurrentUserId();
        TaskResponse response = taskService.updateTask(userId, taskId, request);
        return ResponseEntity.ok(ApiResponse.success("Task updated", response));
    }

    @DeleteMapping("/{taskId}")
    @Operation(summary = "Delete a task")
    public ResponseEntity<ApiResponse<Void>> deleteTask(@PathVariable Long taskId) {
        Long userId = authUtil.getCurrentUserId();
        taskService.deleteTask(userId, taskId);
        return ResponseEntity.ok(ApiResponse.success("Task deleted"));
    }

    @PatchMapping("/{taskId}/assign/{assigneeId}")
    @Operation(summary = "Assign task to a user")
    public ResponseEntity<ApiResponse<TaskResponse>> assignTask(
            @PathVariable Long taskId,
            @PathVariable Long assigneeId) {
        Long userId = authUtil.getCurrentUserId();
        TaskResponse response = taskService.assignTask(userId, taskId, assigneeId);
        return ResponseEntity.ok(ApiResponse.success("Task assigned", response));
    }

    @PatchMapping("/{taskId}/status")
    @Operation(summary = "Update task status (e.g., mark as completed)")
    public ResponseEntity<ApiResponse<TaskResponse>> updateStatus(
            @PathVariable Long taskId,
            @RequestParam TaskStatus status) {
        Long userId = authUtil.getCurrentUserId();
        TaskResponse response = taskService.updateTaskStatus(userId, taskId, status);
        return ResponseEntity.ok(ApiResponse.success("Task status updated", response));
    }

    @GetMapping("/my")
    @Operation(summary = "Get my tasks with optional filtering and search")
    public ResponseEntity<ApiResponse<Page<TaskResponse>>> getMyTasks(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) String query,
            @PageableDefault(size = 20, sort = "createdAt",
                    direction = Sort.Direction.DESC) Pageable pageable) {
        Long userId = authUtil.getCurrentUserId();
        Page<TaskResponse> response = taskService.getMyTasks(userId, status, query, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/team/{teamId}")
    @Operation(summary = "Get tasks for a team with optional filtering and search")
    public ResponseEntity<ApiResponse<Page<TaskResponse>>> getTeamTasks(
            @PathVariable Long teamId,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) String query,
            @PageableDefault(size = 20, sort = "createdAt",
                    direction = Sort.Direction.DESC) Pageable pageable) {
        Long userId = authUtil.getCurrentUserId();
        Page<TaskResponse> response = taskService.getTeamTasks(userId, teamId,
                status, query, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
