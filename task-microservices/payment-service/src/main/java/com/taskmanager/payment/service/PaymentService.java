package com.taskmanager.payment.service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import com.taskmanager.payment.entity.*;
import com.taskmanager.payment.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final OrganizationRepository orgRepo;
    private final PlanRepository planRepo;
    private final SubscriptionRepository subRepo;
    private final PaymentRepository paymentRepo;

    @Value("${razorpay.key-id}")
    private String razorpayKeyId;

    @Value("${razorpay.key-secret}")
    private String razorpayKeySecret;

    // --- Organization ---
    @Transactional
    public Organization registerOrganization(Organization org) {
        if (orgRepo.findByEmail(org.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Organization with this email already exists");
        }
        return orgRepo.save(org);
    }

    public Organization getOrganization(Long id) {
        return orgRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Organization not found"));
    }

    // --- Plans ---
    public List<Plan> getAllPlans() { return planRepo.findAll(); }

    @Transactional
    public Plan createPlan(Plan plan) { return planRepo.save(plan); }

    // --- Create Razorpay Order ---
    @Transactional
    public Map<String, Object> createOrder(Long orgId, Long planId) throws RazorpayException {
        Organization org = orgRepo.findById(orgId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found"));
        Plan plan = planRepo.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));

        // Create Razorpay order
        RazorpayClient client = new RazorpayClient(razorpayKeyId, razorpayKeySecret);
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", (int)(plan.getPrice() * 100)); // paise
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", "org_" + orgId + "_plan_" + planId);

        Order razorpayOrder = client.orders.create(orderRequest);

        // Save payment record
        Payment payment = Payment.builder()
                .organization(org)
                .razorpayOrderId(razorpayOrder.get("id"))
                .amount(plan.getPrice())
                .currency("INR")
                .status("CREATED")
                .build();
        paymentRepo.save(payment);

        return Map.of(
                "orderId", razorpayOrder.get("id"),
                "amount", plan.getPrice(),
                "currency", "INR",
                "keyId", razorpayKeyId,
                "orgName", org.getName(),
                "orgEmail", org.getEmail(),
                "planName", plan.getName()
        );
    }

    // --- Verify & Capture Payment ---
    @Transactional
    public Map<String, String> verifyPayment(String razorpayOrderId, String razorpayPaymentId,
                                              String razorpaySignature, Long planId) throws RazorpayException {
        // Verify signature
        JSONObject attributes = new JSONObject();
        attributes.put("razorpay_order_id", razorpayOrderId);
        attributes.put("razorpay_payment_id", razorpayPaymentId);
        attributes.put("razorpay_signature", razorpaySignature);

        boolean isValid = Utils.verifyPaymentSignature(attributes, razorpayKeySecret);

        Payment payment = paymentRepo.findByRazorpayOrderId(razorpayOrderId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found"));

        if (!isValid) {
            payment.setStatus("FAILED");
            paymentRepo.save(payment);
            throw new IllegalArgumentException("Payment verification failed");
        }

        // Update payment
        payment.setRazorpayPaymentId(razorpayPaymentId);
        payment.setRazorpaySignature(razorpaySignature);
        payment.setStatus("SUCCESS");
        paymentRepo.save(payment);

        // Activate subscription
        Plan plan = planRepo.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));

        Subscription subscription = Subscription.builder()
                .organization(payment.getOrganization())
                .plan(plan)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusMonths(plan.getDurationMonths()))
                .status("ACTIVE")
                .autoRenew(false)
                .build();
        subRepo.save(subscription);

        payment.setSubscription(subscription);
        paymentRepo.save(payment);

        return Map.of("status", "SUCCESS", "subscriptionId", subscription.getId().toString());
    }

    // --- Subscription ---
    public Subscription getActiveSubscription(Long orgId) {
        return subRepo.findByOrganizationIdAndStatus(orgId, "ACTIVE")
                .orElseThrow(() -> new IllegalArgumentException("No active subscription found"));
    }

    // --- Payment History ---
    public List<Payment> getPaymentHistory(Long orgId) {
        return paymentRepo.findByOrganizationIdOrderByCreatedAtDesc(orgId);
    }
}
