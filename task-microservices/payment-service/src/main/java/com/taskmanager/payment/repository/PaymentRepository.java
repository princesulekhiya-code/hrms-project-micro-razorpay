package com.taskmanager.payment.repository;

import com.taskmanager.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByRazorpayOrderId(String razorpayOrderId);
    List<Payment> findByOrganizationIdOrderByCreatedAtDesc(Long orgId);
}
