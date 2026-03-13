package com.taskmanager.task.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name = "task_history")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class TaskHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;

    @ManyToOne @JoinColumn(name = "task_id") private Task task;

    @Column(nullable = false) private String fromStatus;
    @Column(nullable = false) private String toStatus;
    private Long changedBy;
    private LocalDateTime changedAt;
    private String comment;
}
