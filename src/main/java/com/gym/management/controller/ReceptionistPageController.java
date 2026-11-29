package com.gym.management.controller;

import com.gym.management.dto.ReceptionDtos;
import com.gym.management.model.enums.PaymentMethodType;
import com.gym.management.model.enums.Role;
import com.gym.management.model.enums.SessionStatus;
import com.gym.management.service.BookingService;
import com.gym.management.service.CheckInService;
import com.gym.management.service.SessionService;
import com.gym.management.service.SubscriptionPlanService;
import com.gym.management.service.SubscriptionService;
import com.gym.management.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/receptionist")
public class ReceptionistPageController {

    private final UserService userService;
    private final CheckInService checkInService;
    private final SubscriptionService subscriptionService;
    private final SubscriptionPlanService planService;
    private final BookingService bookingService;
    private final SessionService sessionService;

    public ReceptionistPageController(UserService userService,
                                      CheckInService checkInService,
                                      SubscriptionService subscriptionService,
                                      SubscriptionPlanService planService,
                                      BookingService bookingService,
                                      SessionService sessionService) {
        this.userService = userService;
        this.checkInService = checkInService;
        this.subscriptionService = subscriptionService;
        this.planService = planService;
        this.bookingService = bookingService;
        this.sessionService = sessionService;
    }

    @GetMapping
    public String page(@RequestParam(required = false) Long memberId, Model model) {
        LocalDateTime now = LocalDateTime.now();
        model.addAttribute("members", userService.list(Role.MEMBER));
        model.addAttribute("plans", planService.list().stream()
                .filter(plan -> plan.active())
                .toList());
        model.addAttribute("sessions", sessionService.list(null, null).stream()
                .filter(session -> session.status() == SessionStatus.SCHEDULED)
                .filter(session -> session.startTime().isAfter(now))
                .toList());
        model.addAttribute("openCheckIns", checkInService.openCheckIns());
        model.addAttribute("paymentMethods", PaymentMethodType.values());
        model.addAttribute("selectedMemberId", memberId);
        if (memberId != null) {
            model.addAttribute("memberSubscriptions", subscriptionService.listByUser(memberId));
            model.addAttribute("memberBookings", bookingService.listByUser(memberId));
        }
        return "receptionist/index";
    }

    @PostMapping("/visitors")
    public String registerVisitor(@RequestParam String firstName,
                                  @RequestParam String lastName,
                                  @RequestParam String email,
                                  @RequestParam String password,
                                  @RequestParam(required = false) String phone,
                                  RedirectAttributes redirect) {
        try {
            userService.registerVisitor(new ReceptionDtos.RegisterVisitorRequest(
                    firstName, lastName, email, password, phone));
            redirect.addFlashAttribute("message", "Visiteur enregistré");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/receptionist";
    }

    @PostMapping("/subscriptions")
    public String createSubscription(@RequestParam Long userId,
                                     @RequestParam Long planId,
                                     @RequestParam PaymentMethodType method,
                                     @RequestParam(required = false) String reference,
                                     RedirectAttributes redirect) {
        try {
            subscriptionService.create(new ReceptionDtos.CreateSubscriptionRequest(
                    userId, planId, method, reference));
            redirect.addFlashAttribute("message", "Abonnement créé");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/receptionist";
    }

    @PostMapping("/subscriptions/{id}/cancel")
    public String cancelSubscription(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            subscriptionService.cancel(id);
            redirect.addFlashAttribute("message", "Abonnement annulé");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/receptionist";
    }

    @PostMapping("/subscriptions/{id}/renew")
    public String renewSubscription(@PathVariable Long id,
                                    @RequestParam(required = false) PaymentMethodType method,
                                    @RequestParam(required = false) String reference,
                                    RedirectAttributes redirect) {
        try {
            subscriptionService.renew(id, method, reference);
            redirect.addFlashAttribute("message", "Abonnement renouvelé");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/receptionist";
    }

    @PostMapping("/bookings")
    public String createBooking(@RequestParam Long userId,
                                @RequestParam Long sessionId,
                                RedirectAttributes redirect) {
        try {
            bookingService.bookForMember(new ReceptionDtos.CreateBookingRequest(userId, sessionId));
            redirect.addFlashAttribute("message", "Réservation confirmée");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/receptionist";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancelBooking(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            bookingService.cancel(id);
            redirect.addFlashAttribute("message", "Réservation annulée");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/receptionist";
    }

    @PostMapping("/members/{userId}/check-in")
    public String checkIn(@PathVariable Long userId, RedirectAttributes redirect) {
        try {
            checkInService.checkInMember(userId);
            redirect.addFlashAttribute("message", "Check-in effectué");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/receptionist";
    }

    @PostMapping("/members/{userId}/check-out")
    public String checkOut(@PathVariable Long userId, RedirectAttributes redirect) {
        try {
            checkInService.checkOutMember(userId);
            redirect.addFlashAttribute("message", "Check-out effectué");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/receptionist";
    }
}
