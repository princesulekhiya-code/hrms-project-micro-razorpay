package com.taskmanager.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name = "payments")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;

    @ManyToOne @JoinColumn(name = "organization_id") private Organization organization;
    @ManyToOne @JoinColumn(name = "subscription_id") private Subscription subscription;

    private String razorpayOrderId;
    private String razorpayPaymentId;
    private String razorpaySignature;

    @Column(nullable = false) private Double amount;
    @Column(nullable = false) private String currency;
    @Column(nullable = false) private String status; // CREATED, SUCCESS, FAILED, REFUNDED

    private LocalDateTime createdAt;
    @PrePersist void onCreate() { createdAt = LocalDateTime.now(); }
}
