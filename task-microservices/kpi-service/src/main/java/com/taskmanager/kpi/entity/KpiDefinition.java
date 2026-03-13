package com.taskmanager.kpi.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "kpi_definitions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class KpiDefinition {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String name;
    private String description;
    @Column(name = "calculation_logic") private String calculationLogic;
}
