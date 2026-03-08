package com.taskmaster.service.impl;

import com.taskmaster.dto.request.TaskRequest;
import com.taskmaster.dto.response.TaskResponse;
import com.taskmaster.dto.response.UserResponse;
import com.taskmaster.entity.Task;
import com.taskmaster.entity.Team;
import com.taskmaster.entity.User;
import com.taskmaster.enums.NotificationType;
import com.taskmaster.enums.TaskStatus;
import com.taskmaster.exception.BadRequestException;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.exception.UnauthorizedException;
import com.taskmaster.repository.TaskRepository;
import com.taskmaster.repository.TeamMemberRepository;
import com.taskmaster.repository.TeamRepository;
import com.taskmaster.repository.UserRepository;
import com.taskmaster.service.NotificationService;
import com.taskmaster.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public TaskResponse createTask(Long userId, TaskRequest request) {
        User creator = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : TaskStatus.OPEN)
                .priority(request.getPriority() != null ? request.getPriority() : com.taskmaster.enums.TaskPriority.MEDIUM)
                .dueDate(request.getDueDate())
                .creator(creator)
                .build();

        if (request.getTeamId() != null) {
            Team team = teamRepository.findById(request.getTeamId())
                    .orElseThrow(() -> new ResourceNotFoundException("Team not found"));
            if (!teamMemberRepository.existsByTeamIdAndUserId(team.getId(), userId)) {
                throw new UnauthorizedException("You are not a member of this team");
            }
            task.setTeam(team);
        }

        if (request.getAssigneeId() != null) {
            User assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee not found"));
            task.setAssignee(assignee);

            if (!assignee.getId().equals(userId)) {
                notificationService.sendNotification(
                        assignee,
                        "You have been assigned to task: " + task.getTitle(),
                        NotificationType.TASK_ASSIGNED,
                        task
                );
            }
        }

        task = taskRepository.save(task);
        return mapToTaskResponse(task);
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponse getTask(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        return mapToTaskResponse(task);
    }

    @Override
    @Transactional
    public TaskResponse updateTask(Long userId, Long taskId, TaskRequest request) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        validateTaskAccess(task, userId);

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        if (request.getStatus() != null) task.setStatus(request.getStatus());
        if (request.getPriority() != null) task.setPriority(request.getPriority());
        task.setDueDate(request.getDueDate());

        if (request.getAssigneeId() != null) {
            User assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee not found"));
            User oldAssignee = task.getAssignee();
            task.setAssignee(assignee);

            if (oldAssignee == null || !oldAssignee.getId().equals(assignee.getId())) {
                notificationService.sendNotification(
                        assignee,
                        "You have been assigned to task: " + task.getTitle(),
                        NotificationType.TASK_ASSIGNED,
                        task
                );
            }
        }

        task = taskRepository.save(task);

        if (task.getAssignee() != null && !task.getAssignee().getId().equals(userId)) {
            notificationService.sendNotification(
                    task.getAssignee(),
                    "Task updated: " + task.getTitle(),
                    NotificationType.TASK_UPDATED,
                    task
            );
        }

        return mapToTaskResponse(task);
    }

    @Override
    @Transactional
    public void deleteTask(Long userId, Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        validateTaskAccess(task, userId);
        taskRepository.delete(task);
    }

    @Override
    @Transactional
    public TaskResponse assignTask(Long userId, Long taskId, Long assigneeId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        validateTaskAccess(task, userId);

        User assignee = userRepository.findById(assigneeId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignee not found"));

        if (task.getTeam() != null &&
                !teamMemberRepository.existsByTeamIdAndUserId(task.getTeam().getId(), assigneeId)) {
            throw new BadRequestException("Assignee is not a member of the team");
        }

        task.setAssignee(assignee);
        task = taskRepository.save(task);

        if (!assignee.getId().equals(userId)) {
            notificationService.sendNotification(
                    assignee,
                    "You have been assigned to task: " + task.getTitle(),
                    NotificationType.TASK_ASSIGNED,
                    task
            );
        }

        return mapToTaskResponse(task);
    }

    @Override
    @Transactional
    public TaskResponse updateTaskStatus(Long userId, Long taskId, TaskStatus status) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        if (!task.getCreator().getId().equals(userId) &&
                (task.getAssignee() == null || !task.getAssignee().getId().equals(userId))) {
            throw new UnauthorizedException("You don't have permission to update this task's status");
        }

        task.setStatus(status);
        task = taskRepository.save(task);

        if (status == TaskStatus.COMPLETED && task.getCreator() != null
                && !task.getCreator().getId().equals(userId)) {
            notificationService.sendNotification(
                    task.getCreator(),
                    "Task completed: " + task.getTitle(),
                    NotificationType.TASK_COMPLETED,
                    task
            );
        }

        return mapToTaskResponse(task);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TaskResponse> getMyTasks(Long userId, TaskStatus status,
                                          String query, Pageable pageable) {
        return taskRepository.findTasksForUser(userId, status, query, pageable)
                .map(this::mapToTaskResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TaskResponse> getTeamTasks(Long userId, Long teamId, TaskStatus status,
                                            String query, Pageable pageable) {
        if (!teamMemberRepository.existsByTeamIdAndUserId(teamId, userId)) {
            throw new UnauthorizedException("You are not a member of this team");
        }

        if (query != null && !query.isBlank()) {
            return taskRepository.searchByTeam(teamId, query, pageable)
                    .map(this::mapToTaskResponse);
        }
        if (status != null) {
            return taskRepository.findByTeamIdAndStatus(teamId, status, pageable)
                    .map(this::mapToTaskResponse);
        }
        return taskRepository.findByTeamId(teamId, pageable)
                .map(this::mapToTaskResponse);
    }

    private void validateTaskAccess(Task task, Long userId) {
        boolean isCreator = task.getCreator().getId().equals(userId);
        boolean isTeamMember = task.getTeam() != null &&
                teamMemberRepository.existsByTeamIdAndUserId(task.getTeam().getId(), userId);

        if (!isCreator && !isTeamMember) {
            throw new UnauthorizedException("You don't have permission to modify this task");
        }
    }

    private TaskResponse mapToTaskResponse(Task task) {
        UserResponse assigneeResponse = task.getAssignee() != null
                ? AuthServiceImpl.mapToUserResponse(task.getAssignee()) : null;

        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .dueDate(task.getDueDate())
                .assignee(assigneeResponse)
                .creator(AuthServiceImpl.mapToUserResponse(task.getCreator()))
                .teamId(task.getTeam() != null ? task.getTeam().getId() : null)
                .teamName(task.getTeam() != null ? task.getTeam().getName() : null)
                .commentCount(task.getComments() != null ? task.getComments().size() : 0)
                .attachmentCount(task.getAttachments() != null ? task.getAttachments().size() : 0)
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }
}
