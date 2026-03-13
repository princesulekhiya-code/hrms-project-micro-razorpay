package com.taskmanager.task.controller;

import com.taskmanager.task.dto.*;
import com.taskmanager.task.entity.TaskHistory;
import com.taskmanager.task.enums.TaskStatus;
import com.taskmanager.task.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse create(@Valid @RequestBody CreateTaskRequest request,
                               @RequestHeader("X-User-Email") String userEmail) {
        return taskService.createTask(request, userEmail);
    }

    @GetMapping
    public Page<TaskResponse> list(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestHeader("X-User-Email") String userEmail,
            @RequestHeader("X-User-Role") String userRole) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        if (userRole.equals("ADMIN") || userRole.equals("MANAGER")) {
            return taskService.listTasks(status, pageable);
        }
        return taskService.listMyTasks(userEmail, status, pageable);
    }

    @PatchMapping("/{id}/status")
    public TaskResponse updateStatus(@PathVariable Long id,
                                     @RequestBody UpdateTaskStatusRequest request,
                                     @RequestHeader("X-User-Email") String userEmail) {
        return taskService.updateStatus(id, request, userEmail);
    }

    @GetMapping("/dashboard")
    public TaskDashboardResponse getDashboard(@RequestHeader("X-User-Email") String userEmail) {
        return taskService.getDashboard(userEmail);
    }

    @PostMapping("/{id}/comments")
    public TaskCommentResponse addComment(@PathVariable Long id,
                                          @RequestBody TaskCommentRequest request,
                                          @RequestHeader("X-User-Email") String userEmail) {
        return taskService.addComment(id, request, userEmail);
    }

    @GetMapping("/{id}/comments")
    public List<TaskCommentResponse> getComments(@PathVariable Long id) {
        return taskService.getComments(id);
    }

    @GetMapping("/{taskId}/history")
    public List<TaskHistory> getHistory(@PathVariable Long taskId) {
        return taskService.getHistory(taskId);
    }
}
