package com.taskmanager.payment.repository;

import com.taskmanager.payment.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    Optional<Subscription> findByOrganizationIdAndStatus(Long orgId, String status);
}
