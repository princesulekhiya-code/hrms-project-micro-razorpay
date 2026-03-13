package com.taskmanager.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity @Table(name = "subscriptions")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Subscription {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;

    @ManyToOne @JoinColumn(name = "organization_id") private Organization organization;
    @ManyToOne @JoinColumn(name = "plan_id") private Plan plan;

    private LocalDate startDate;
    private LocalDate endDate;

    @Column(nullable = false) private String status; // ACTIVE, EXPIRED, CANCELLED

    @Column(columnDefinition = "boolean default false") private boolean autoRenew;
}
