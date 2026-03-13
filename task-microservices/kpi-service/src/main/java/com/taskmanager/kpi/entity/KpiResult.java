package com.taskmanager.kpi.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name = "kpi_results")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class KpiResult {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne @JoinColumn(name = "kpi_id") private KpiDefinition kpi;
    @Column(nullable = false) private Long userId;
    private String period;
    private Double value;
    private String feedback;
    private LocalDateTime createdAt;
    @PrePersist void onCreate() { createdAt = LocalDateTime.now(); }
}
