package com.taskmanager.task.dto;

import com.taskmanager.task.enums.TaskPriority;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateTaskRequest {
    @NotBlank @Size(max = 255) private String title;
    @Size(max = 1000) private String description;
    @NotNull private TaskPriority priority;
    private LocalDate startDate;
    private LocalDate dueDate;
    @NotEmpty private List<Long> assigneeIds; // employee profile IDs
}
