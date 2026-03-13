package com.taskmanager.payment.controller;

import com.razorpay.RazorpayException;
import com.taskmanager.payment.entity.*;
import com.taskmanager.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    // --- Organization ---
    @PostMapping("/organizations")
    @ResponseStatus(HttpStatus.CREATED)
    public Organization registerOrg(@RequestBody Organization org) {
        return paymentService.registerOrganization(org);
    }

    @GetMapping("/organizations/{id}")
    public Organization getOrg(@PathVariable Long id) {
        return paymentService.getOrganization(id);
    }

    // --- Plans ---
    @GetMapping("/plans")
    public List<Plan> getPlans() { return paymentService.getAllPlans(); }

    @PostMapping("/plans")
    @ResponseStatus(HttpStatus.CREATED)
    public Plan createPlan(@RequestBody Plan plan) { return paymentService.createPlan(plan); }

    // --- Razorpay Order ---
    @PostMapping("/orders")
    public Map<String, Object> createOrder(@RequestParam Long orgId, @RequestParam Long planId)
            throws RazorpayException {
        return paymentService.createOrder(orgId, planId);
    }

    // --- Verify Payment ---
    @PostMapping("/verify")
    public Map<String, String> verifyPayment(@RequestBody Map<String, String> paymentData)
            throws RazorpayException {
        return paymentService.verifyPayment(
                paymentData.get("razorpay_order_id"),
                paymentData.get("razorpay_payment_id"),
                paymentData.get("razorpay_signature"),
                Long.parseLong(paymentData.get("plan_id"))
        );
    }

    // --- Subscription ---
    @GetMapping("/subscriptions/{orgId}")
    public Subscription getSubscription(@PathVariable Long orgId) {
        return paymentService.getActiveSubscription(orgId);
    }

    // --- Payment History ---
    @GetMapping("/history/{orgId}")
    public List<Payment> getHistory(@PathVariable Long orgId) {
        return paymentService.getPaymentHistory(orgId);
    }
}
