package com.taskmanager.task.dto;

import lombok.*;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class TaskCommentRequest {
    private String comment;
}
