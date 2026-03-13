package com.taskmanager.payment.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "plans")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Plan {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String name;         // Basic, Premium, Enterprise
    private String description;
    @Column(nullable = false) private Double price;         // in INR
    private int durationMonths;
    private int maxEmployees;
    @Column(columnDefinition = "TEXT") private String features; // JSON string
}
