package com.taskmanager.payment.config;

import com.taskmanager.payment.entity.Plan;
import com.taskmanager.payment.repository.PlanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PlanDataLoader implements CommandLineRunner {

    private final PlanRepository planRepository;
    private final com.taskmanager.payment.repository.OrganizationRepository organizationRepository;

    @Override
    public void run(String... args) throws Exception {
        if (organizationRepository.count() == 0) {
            log.info("Seeding default organization...");
            organizationRepository.save(com.taskmanager.payment.entity.Organization.builder()
                    .name("Acme Corp")
                    .email("acme@test.com")
                    .phone("9999999999")
                    .build());
        }

        if (planRepository.count() == 0) {
            log.info("Seeding default subscription plans...");

            planRepository.save(Plan.builder()
                    .name("Basic")
                    .description("For small teams starting out.")
                    .price(499.0)
                    .durationMonths(1)
                    .maxEmployees(10)
                    .features("Basic task management, 10 employees, Email support")
                    .build());

            planRepository.save(Plan.builder()
                    .name("Premium")
                    .description("Comprehensive features for growing organizations.")
                    .price(1499.0)
                    .durationMonths(1)
                    .maxEmployees(50)
                    .features("Advanced reporting, 50 employees, Priority support, KPI tracking")
                    .build());

            planRepository.save(Plan.builder()
                    .name("Enterprise")
                    .description("Maximum scale and dedicated support.")
                    .price(4999.0)
                    .durationMonths(1)
                    .maxEmployees(500)
                    .features("Everything in Premium, 500 employees, Dedicated account manager, Custom reports")
                    .build());

            log.info("Subscription plans seeded successfully!");
        } else {
            log.info("Subscription plans already exist, skipping seeding.");
        }
    }
}
