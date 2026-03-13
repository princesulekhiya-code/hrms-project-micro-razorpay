package com.taskmanager.task.dto;

import lombok.*;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class TaskDashboardResponse {
    private long open;
    private long inProgress;
    private long completed;
    private long blocked;
    private long total;
}
