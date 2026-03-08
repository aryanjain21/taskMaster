package com.taskmaster.repository;

import com.taskmaster.entity.Task;
import com.taskmaster.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    Page<Task> findByAssigneeId(Long assigneeId, Pageable pageable);

    Page<Task> findByCreatorId(Long creatorId, Pageable pageable);

    Page<Task> findByTeamId(Long teamId, Pageable pageable);

    Page<Task> findByAssigneeIdAndStatus(Long assigneeId, TaskStatus status, Pageable pageable);

    Page<Task> findByTeamIdAndStatus(Long teamId, TaskStatus status, Pageable pageable);

    @Query("SELECT t FROM Task t WHERE t.assignee.id = :userId AND " +
            "(LOWER(t.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(t.description) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Task> searchByAssignee(@Param("userId") Long userId,
                                @Param("query") String query,
                                Pageable pageable);

    @Query("SELECT t FROM Task t WHERE t.team.id = :teamId AND " +
            "(LOWER(t.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(t.description) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Task> searchByTeam(@Param("teamId") Long teamId,
                            @Param("query") String query,
                            Pageable pageable);

    @Query("SELECT t FROM Task t WHERE " +
            "(t.assignee.id = :userId OR t.creator.id = :userId) AND " +
            "(:status IS NULL OR t.status = :status) AND " +
            "(:query IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(t.description) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Task> findTasksForUser(@Param("userId") Long userId,
                                @Param("status") TaskStatus status,
                                @Param("query") String query,
                                Pageable pageable);
}
