package com.gym.gymmanagement.controller;

import com.gym.gymmanagement.model.*;
import com.gym.gymmanagement.service.PaymentService;
import com.gym.gymmanagement.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final SubscriptionService subscriptionService;

    @GetMapping("/subscription/{subId}")
    public String paymentsForSubscription(@PathVariable Long subId, Model model) {
        model.addAttribute("payments", paymentService.findBySubscription(subId));
        model.addAttribute("subscription", subscriptionService.findById(subId));
        return "payment/list";
    }

    @PostMapping("/pay/{subId}")
    public String pay(@PathVariable Long subId,
                      @RequestParam PaymentMethod method) {
        Subscription sub = subscriptionService.findById(subId);
        paymentService.recordPayment(sub, method);
        return "redirect:/subscriptions/my";
    }
}