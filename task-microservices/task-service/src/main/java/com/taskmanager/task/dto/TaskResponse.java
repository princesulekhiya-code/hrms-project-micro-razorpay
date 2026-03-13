package com.taskmanager.task.dto;

import com.taskmanager.task.enums.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class TaskResponse {
    private Long id;
    private String title;
    private String description;
    private TaskPriority priority;
    private TaskStatus status;
    private LocalDate startDate;
    private LocalDate dueDate;
    private List<String> assigneeNames;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
