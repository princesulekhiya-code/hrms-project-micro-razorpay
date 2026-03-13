package com.taskmanager.task.repository;

import com.taskmanager.task.entity.Task;
import com.taskmanager.task.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    Page<Task> findByStatus(TaskStatus status, Pageable pageable);
    long countByStatus(TaskStatus status);

    @Query("select distinct t from Task t join TaskAssignment ta on ta.task = t where ta.assigneeId = :assigneeId and (:status is null or t.status = :status)")
    Page<Task> findByAssigneeIdAndStatus(@Param("assigneeId") Long assigneeId, @Param("status") TaskStatus status, Pageable pageable);

    @Query("select count(distinct t.id) from Task t join TaskAssignment ta on ta.task = t where ta.assigneeId = :assigneeId and (:status is null or t.status = :status)")
    long countByAssigneeIdAndStatus(@Param("assigneeId") Long assigneeId, @Param("status") TaskStatus status);

    @Query("select count(distinct t.id) from Task t join TaskAssignment ta on ta.task = t where ta.assigneeId = :assigneeId")
    long countByAssigneeId(@Param("assigneeId") Long assigneeId);

    @Query("select count(distinct t.id) from Task t join TaskAssignment ta on ta.task = t where ta.assigneeId = :assigneeId and t.dueDate is not null and t.dueDate < :today and t.status <> 'COMPLETED'")
    long countOverdueByAssignee(@Param("assigneeId") Long assigneeId, @Param("today") LocalDate today);

    List<Task> findByStatusNotAndDueDateBefore(TaskStatus status, LocalDate date);
}
