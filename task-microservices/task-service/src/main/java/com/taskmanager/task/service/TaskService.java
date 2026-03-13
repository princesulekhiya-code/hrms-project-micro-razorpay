package com.taskmanager.task.service;

import com.taskmanager.task.client.*;
import com.taskmanager.task.dto.*;
import com.taskmanager.task.entity.*;
import com.taskmanager.task.enums.*;
import com.taskmanager.task.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskService {

    private final TaskRepository taskRepo;
    private final TaskAssignmentRepository assignmentRepo;
    private final TaskCommentRepository commentRepo;
    private final TaskHistoryRepository historyRepo;
    private final UserServiceClient userClient;
    private final AuthServiceClient authClient;
    private final AuditServiceClient auditClient;

    @Transactional
    public TaskResponse createTask(CreateTaskRequest req, String userEmail) {
        // Validate date range
        if (req.getStartDate() != null && req.getDueDate() != null
                && req.getDueDate().isBefore(req.getStartDate())) {
            throw new IllegalArgumentException("Due date cannot be before start date");
        }

        var currentUser = authClient.getUserByEmail(userEmail);

        Task task = Task.builder()
                .title(req.getTitle())
                .description(req.getDescription())
                .priority(req.getPriority())
                .status(TaskStatus.OPEN)
                .startDate(req.getStartDate())
                .dueDate(req.getDueDate())
                .build();
        task = taskRepo.save(task);

        // Create assignments
        List<String> assigneeNames = new ArrayList<>();
        for (Long assigneeId : req.getAssigneeIds()) {
            try {
                var emp = userClient.getEmployee(assigneeId);
                TaskAssignment assignment = TaskAssignment.builder()
                        .task(task)
                        .assigneeId(assigneeId)
                        .assignmentStatus(TaskAssignmentStatus.ASSIGNED)
                        .build();
                assignmentRepo.save(assignment);
                assigneeNames.add(emp.fullName());
            } catch (Exception e) {
                log.warn("Failed to assign task to employee {}: {}", assigneeId, e.getMessage());
            }
        }

        // Log history
        saveHistory(task, null, TaskStatus.OPEN, currentUser.id(), "Task created");

        // Audit
        logAudit(currentUser.id(), "TASK_CREATED", "Task", task.getId(), "Task '" + task.getTitle() + "' created");

        return toResponse(task, assigneeNames);
    }

    @Transactional
    public TaskResponse updateStatus(Long taskId, UpdateTaskStatusRequest req, String userEmail) {
        Task task = taskRepo.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found"));

        var currentUser = authClient.getUserByEmail(userEmail);
        TaskStatus newStatus = TaskStatus.valueOf(req.getStatus().toUpperCase());
        TaskStatus oldStatus = task.getStatus();

        // Validate transition
        validateStatusTransition(oldStatus, newStatus, currentUser.role());

        task.setStatus(newStatus);
        if (req.getRemarks() != null) task.setRemarks(req.getRemarks());
        taskRepo.save(task);

        saveHistory(task, oldStatus, newStatus, currentUser.id(), req.getRemarks());
        logAudit(currentUser.id(), "TASK_STATUS_UPDATED", "Task", task.getId(),
                oldStatus + " → " + newStatus);

        return toResponse(task, getAssigneeNames(taskId));
    }

    private void validateStatusTransition(TaskStatus from, TaskStatus to, String role) {
        Set<TaskStatus> allowed = switch (from) {
            case OPEN -> Set.of(TaskStatus.DRAFT, TaskStatus.IN_PROGRESS);
            case DRAFT -> Set.of(TaskStatus.REVIEW);
            case REVIEW -> Set.of(TaskStatus.APPROVED, TaskStatus.REJECTED);
            case APPROVED -> Set.of(TaskStatus.COMPLETED);
            case REJECTED -> Set.of(TaskStatus.REWORK);
            case REWORK -> Set.of(TaskStatus.REVIEW);
            case IN_PROGRESS -> Set.of(TaskStatus.COMPLETED, TaskStatus.BLOCKED);
            case BLOCKED -> Set.of(TaskStatus.IN_PROGRESS);
            case COMPLETED -> Set.of();
        };

        if (!allowed.contains(to)) {
            throw new IllegalArgumentException(
                    "Invalid status transition: " + from + " → " + to + ". Allowed: " + allowed);
        }

        // Only ADMIN/MANAGER can approve/reject
        if ((to == TaskStatus.APPROVED || to == TaskStatus.REJECTED)
                && !role.equals("ADMIN") && !role.equals("MANAGER")) {
            throw new IllegalArgumentException("Only ADMIN or MANAGER can approve/reject tasks");
        }
    }

    public Page<TaskResponse> listTasks(TaskStatus status, Pageable pageable) {
        Page<Task> tasks = (status != null)
                ? taskRepo.findByStatus(status, pageable)
                : taskRepo.findAll(pageable);
        return tasks.map(t -> toResponse(t, getAssigneeNames(t.getId())));
    }

    public Page<TaskResponse> listMyTasks(String userEmail, TaskStatus status, Pageable pageable) {
        var currentUser = authClient.getUserByEmail(userEmail);
        try {
            var emp = userClient.getEmployeeByUserId(currentUser.id());
            return taskRepo.findByAssigneeIdAndStatus(emp.id(), status, pageable)
                    .map(t -> toResponse(t, getAssigneeNames(t.getId())));
        } catch (Exception e) {
            return Page.empty(pageable);
        }
    }

    public TaskDashboardResponse getDashboard(String userEmail) {
        var currentUser = authClient.getUserByEmail(userEmail);
        String role = currentUser.role();

        if (role.equals("ADMIN") || role.equals("MANAGER")) {
            return TaskDashboardResponse.builder()
                    .open(taskRepo.countByStatus(TaskStatus.OPEN))
                    .inProgress(taskRepo.countByStatus(TaskStatus.IN_PROGRESS))
                    .completed(taskRepo.countByStatus(TaskStatus.COMPLETED))
                    .blocked(taskRepo.countByStatus(TaskStatus.BLOCKED))
                    .total(taskRepo.count())
                    .build();
        } else {
            try {
                var emp = userClient.getEmployeeByUserId(currentUser.id());
                return TaskDashboardResponse.builder()
                        .open(taskRepo.countByAssigneeIdAndStatus(emp.id(), TaskStatus.OPEN))
                        .inProgress(taskRepo.countByAssigneeIdAndStatus(emp.id(), TaskStatus.IN_PROGRESS))
                        .completed(taskRepo.countByAssigneeIdAndStatus(emp.id(), TaskStatus.COMPLETED))
                        .blocked(taskRepo.countByAssigneeIdAndStatus(emp.id(), TaskStatus.BLOCKED))
                        .total(taskRepo.countByAssigneeId(emp.id()))
                        .build();
            } catch (Exception e) {
                return TaskDashboardResponse.builder().build();
            }
        }
    }

    @Transactional
    public TaskCommentResponse addComment(Long taskId, TaskCommentRequest req, String userEmail) {
        Task task = taskRepo.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found"));
        var currentUser = authClient.getUserByEmail(userEmail);

        TaskComment comment = TaskComment.builder()
                .task(task)
                .authorId(currentUser.id())
                .comment(req.getComment())
                .build();
        comment = commentRepo.save(comment);

        return TaskCommentResponse.builder()
                .id(comment.getId())
                .taskId(taskId)
                .authorId(currentUser.id())
                .authorName(currentUser.fullName())
                .comment(comment.getComment())
                .createdAt(comment.getCreatedAt())
                .build();
    }

    public List<TaskCommentResponse> getComments(Long taskId) {
        return commentRepo.findByTaskId(taskId).stream().map(c -> {
            String authorName;
            try {
                authorName = authClient.getUserById(c.getAuthorId()).fullName();
            } catch (Exception e) { authorName = "Unknown"; }
            return TaskCommentResponse.builder()
                    .id(c.getId()).taskId(taskId).authorId(c.getAuthorId())
                    .authorName(authorName).comment(c.getComment()).createdAt(c.getCreatedAt())
                    .build();
        }).toList();
    }

    public List<TaskHistory> getHistory(Long taskId) {
        return historyRepo.findByTaskId(taskId);
    }

    // — Helpers —
    private List<String> getAssigneeNames(Long taskId) {
        return assignmentRepo.findByTaskId(taskId).stream().map(a -> {
            try { return userClient.getEmployee(a.getAssigneeId()).fullName(); }
            catch (Exception e) { return "Unknown"; }
        }).toList();
    }

    private void saveHistory(Task task, TaskStatus from, TaskStatus to, Long userId, String comment) {
        historyRepo.save(TaskHistory.builder()
                .task(task)
                .fromStatus(from != null ? from.name() : "NONE")
                .toStatus(to.name())
                .changedBy(userId)
                .changedAt(LocalDateTime.now())
                .comment(comment)
                .build());
    }

    private void logAudit(Long userId, String action, String entity, Long entityId, String details) {
        try {
            auditClient.logAudit(new AuditServiceClient.AuditLogRequest(userId, action, entity, entityId, details));
        } catch (Exception e) {
            log.warn("Failed to log audit: {}", e.getMessage());
        }
    }

    private TaskResponse toResponse(Task t, List<String> assigneeNames) {
        return TaskResponse.builder()
                .id(t.getId()).title(t.getTitle()).description(t.getDescription())
                .priority(t.getPriority()).status(t.getStatus())
                .startDate(t.getStartDate()).dueDate(t.getDueDate())
                .assigneeNames(assigneeNames)
                .createdAt(t.getCreatedAt()).updatedAt(t.getUpdatedAt())
                .build();
    }
}
