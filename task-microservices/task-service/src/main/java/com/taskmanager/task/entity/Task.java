package com.taskmanager.task.entity;

import com.taskmanager.task.enums.*;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity @Table(name = "tasks")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Task {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String title;
    @Column(length = 1000) private String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private TaskPriority priority;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private TaskStatus status;
    private LocalDate startDate;
    private LocalDate dueDate;
    @Column(length = 2000) private String remarks;
    @Column(columnDefinition = "int default 0") private int escalationLevel;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist void onCreate() { createdAt = LocalDateTime.now(); updatedAt = createdAt; }
    @PreUpdate void onUpdate() { updatedAt = LocalDateTime.now(); }
}
