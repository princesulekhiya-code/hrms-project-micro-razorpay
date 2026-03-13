package com.taskmanager.task.dto;

import lombok.*;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class UpdateTaskStatusRequest {
    private String status;
    private String remarks;
}
