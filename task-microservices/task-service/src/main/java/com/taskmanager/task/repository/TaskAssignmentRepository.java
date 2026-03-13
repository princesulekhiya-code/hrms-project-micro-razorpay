package com.taskmanager.task.repository;

import com.taskmanager.task.entity.TaskAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TaskAssignmentRepository extends JpaRepository<TaskAssignment, Long> {
    List<TaskAssignment> findByTaskId(Long taskId);
    List<TaskAssignment> findByAssigneeId(Long assigneeId);
    boolean existsByTaskIdAndAssigneeId(Long taskId, Long assigneeId);
}
