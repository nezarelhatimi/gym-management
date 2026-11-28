package com.gym.gymmanagement.controller;

import com.gym.gymmanagement.model.User;
import com.gym.gymmanagement.service.SubscriptionPlanService;
import com.gym.gymmanagement.service.SubscriptionService;
import com.gym.gymmanagement.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final SubscriptionPlanService planService;
    private final UserService userService;

    @GetMapping("/plans")
    public String browsePlans(Model model) {
        model.addAttribute("plans", planService.findActive());
        return "subscription/plans";
    }

    @PostMapping("/subscribe/{planId}")
    public String subscribe(@PathVariable Long planId,
                            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByEmail(userDetails.getUsername());
        var plan = planService.findById(planId);
        subscriptionService.create(user, plan);
        return "redirect:/subscriptions/my";
    }

    @GetMapping("/my")
    public String mySubscriptions(Model model,
                                  @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByEmail(userDetails.getUsername());
        model.addAttribute("subscriptions", subscriptionService.findByUser(user.getId()));
        return "subscription/my";
    }

    @PostMapping("/cancel/{id}")
    public String cancel(@PathVariable Long id) {
        subscriptionService.cancel(id);
        return "redirect:/subscriptions/my";
    }
}