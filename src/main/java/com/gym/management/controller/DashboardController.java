package com.gym.management.controller;

import com.gym.management.dto.AdminDtos;
import com.gym.management.dto.ReportDtos;
import com.gym.management.dto.SessionDtos;
import com.gym.management.model.User;
import com.gym.management.model.enums.SessionStatus;
import com.gym.management.repository.UserRepository;
import com.gym.management.service.CheckInService;
import com.gym.management.service.ReportService;
import com.gym.management.service.SessionService;
import com.gym.management.service.SubscriptionPlanService;
import com.gym.management.service.SubscriptionService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
public class DashboardController {

    private final ReportService reportService;
    private final SessionService sessionService;
    private final CheckInService checkInService;
    private final SubscriptionPlanService planService;
    private final SubscriptionService subscriptionService;
    private final UserRepository userRepository;

    public DashboardController(ReportService reportService,
                               SessionService sessionService,
                               CheckInService checkInService,
                               SubscriptionPlanService planService,
                               SubscriptionService subscriptionService,
                               UserRepository userRepository) {
        this.reportService = reportService;
        this.sessionService = sessionService;
        this.checkInService = checkInService;
        this.planService = planService;
        this.subscriptionService = subscriptionService;
        this.userRepository = userRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        ReportDtos.SubscriptionReport subscriptions = reportService.subscriptionReport();

        LocalDateTime weekStart = LocalDate.now()
                .with(DayOfWeek.MONDAY)
                .atStartOfDay();
        LocalDateTime weekEnd = weekStart.plusDays(7);
        long sessionsThisWeek = sessionService.list(weekStart, weekEnd).size();

        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        long checkInsThisMonth = checkInService.listBetween(monthStart, LocalDateTime.now()).size();

        List<AdminDtos.PlanResponse> availablePlans = planService.list().stream()
                .filter(AdminDtos.PlanResponse::active)
                .toList();

        LocalDateTime now = LocalDateTime.now();
        List<SessionDtos.SessionResponse> upcomingSessions = sessionService.list(null, null).stream()
                .filter(session -> session.status() == SessionStatus.SCHEDULED)
                .filter(session -> session.startTime().isAfter(now))
                .limit(6)
                .toList();

        User user = authentication != null
                ? userRepository.findByEmail(authentication.getName()).orElse(null)
                : null;

        model.addAttribute("currentUser", user);
        model.addAttribute("subscriptionReport", subscriptions);
        model.addAttribute("sessionsThisWeek", sessionsThisWeek);
        model.addAttribute("checkInsThisMonth", checkInsThisMonth);
        model.addAttribute("availablePlans", availablePlans);
        model.addAttribute("upcomingSessions", upcomingSessions);
        model.addAttribute("mySubscriptions", user != null
                ? subscriptionService.listByUser(user.getId())
                : List.of());

        return "dashboard";
    }
}
