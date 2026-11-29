package com.gym.management.controller;

import com.gym.management.model.enums.PaymentMethodType;
import com.gym.management.repository.PaymentRepository;
import com.gym.management.service.SubscriptionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentRepository paymentRepository;
    private final SubscriptionService subscriptionService;

    public PaymentController(PaymentRepository paymentRepository,
                             SubscriptionService subscriptionService) {
        this.paymentRepository = paymentRepository;
        this.subscriptionService = subscriptionService;
    }

    @GetMapping("/subscription/{subId}")
    public String paymentsForSubscription(@PathVariable Long subId, Model model) {
        model.addAttribute("payments",
                paymentRepository.findBySubscriptionIdOrderByPaymentDateDesc(subId));
        model.addAttribute("subscription", subscriptionService.get(subId));
        return "payment/list";
    }

    @PostMapping("/pay/{subId}")
    public String pay(@PathVariable Long subId,
                      @RequestParam(defaultValue = "CASH") PaymentMethodType method) {
        subscriptionService.renew(subId, method, null);
        return "redirect:/subscriptions/my";
    }
}
