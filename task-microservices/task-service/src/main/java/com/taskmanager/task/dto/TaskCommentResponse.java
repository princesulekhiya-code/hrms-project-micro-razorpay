package com.taskmanager.task.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class TaskCommentResponse {
    private Long id;
    private Long taskId;
    private Long authorId;
    private String authorName;
    private String comment;
    private LocalDateTime createdAt;
}
