package com.taskmanager.task.entity;

import com.taskmanager.task.enums.TaskAssignmentStatus;
import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "task_assignments")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class TaskAssignment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    @Column(name = "assignee_id", nullable = false) private Long assigneeId; // employee profile ID

    @Enumerated(EnumType.STRING)
    private TaskAssignmentStatus assignmentStatus;
}
