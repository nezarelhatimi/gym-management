package com.gym.management.controller;

import com.gym.management.dto.ReceptionDtos;
import com.gym.management.model.User;
import com.gym.management.model.enums.PaymentMethodType;
import com.gym.management.repository.SubscriptionPlanRepository;
import com.gym.management.repository.UserRepository;
import com.gym.management.service.SubscriptionService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final SubscriptionPlanRepository planRepository;
    private final UserRepository userRepository;

    public SubscriptionController(SubscriptionService subscriptionService,
                                  SubscriptionPlanRepository planRepository,
                                  UserRepository userRepository) {
        this.subscriptionService = subscriptionService;
        this.planRepository = planRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/plans")
    public String browsePlans(Model model) {
        model.addAttribute("plans", planRepository.findByActiveTrue());
        return "subscription/plans";
    }

    @PostMapping("/subscribe/{planId}")
    public String subscribe(@PathVariable Long planId,
                            @RequestParam(defaultValue = "CASH") PaymentMethodType method,
                            @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUser(userDetails);
        subscriptionService.create(new ReceptionDtos.CreateSubscriptionRequest(
                user.getId(), planId, method, null));
        return "redirect:/subscriptions/my";
    }

    @GetMapping("/my")
    public String mySubscriptions(Model model,
                                  @AuthenticationPrincipal UserDetails userDetails) {
        User user = currentUser(userDetails);
        model.addAttribute("subscriptions", subscriptionService.listByUser(user.getId()));
        return "subscription/my";
    }

    @PostMapping("/cancel/{id}")
    public String cancel(@PathVariable Long id) {
        subscriptionService.cancel(id);
        return "redirect:/subscriptions/my";
    }

    private User currentUser(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));
    }
}
