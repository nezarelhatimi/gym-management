package com.gym.management.controller;

import com.gym.management.dto.AdminDtos;
import com.gym.management.dto.ReceptionDtos;
import com.gym.management.dto.SessionDtos;
import com.gym.management.model.enums.PaymentMethodType;
import com.gym.management.model.enums.Role;
import com.gym.management.service.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reception")
@Tag(name = "Réception", description = "Membres, visiteurs, abonnements, réservations et check-in/check-out")
public class ReceptionistController {

    private final UserService userService;
    private final CheckInService checkInService;
    private final SubscriptionService subscriptionService;
    private final BookingService bookingService;
    private final SubscriptionPlanService planService;
    private final SessionService sessionService;

    public ReceptionistController(UserService userService,
                                  CheckInService checkInService,
                                  SubscriptionService subscriptionService,
                                  BookingService bookingService,
                                  SubscriptionPlanService planService,
                                  SessionService sessionService) {
        this.userService = userService;
        this.checkInService = checkInService;
        this.subscriptionService = subscriptionService;
        this.bookingService = bookingService;
        this.planService = planService;
        this.sessionService = sessionService;
    }

    @PostMapping("/visitors")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminDtos.UserResponse registerVisitor(
            @Valid @RequestBody ReceptionDtos.RegisterVisitorRequest request) {
        return userService.registerVisitor(request);
    }

    @GetMapping("/members")
    public List<AdminDtos.UserResponse> members() {
        return userService.list(Role.MEMBER);
    }

    @PostMapping("/members/{userId}/check-in")
    @ResponseStatus(HttpStatus.CREATED)
    public ReceptionDtos.CheckInResponse checkInMember(@PathVariable Long userId) {
        return checkInService.checkInMember(userId);
    }

    @PostMapping("/members/{userId}/check-out")
    public ReceptionDtos.CheckInResponse checkOutMember(@PathVariable Long userId) {
        return checkInService.checkOutMember(userId);
    }

    @GetMapping("/members/{userId}/check-ins")
    public List<ReceptionDtos.CheckInResponse> memberCheckIns(@PathVariable Long userId) {
        return checkInService.listByUser(userId);
    }

    @GetMapping("/check-ins/open")
    public List<ReceptionDtos.CheckInResponse> openCheckIns() {
        return checkInService.openCheckIns();
    }

    @GetMapping("/check-ins")
    public List<ReceptionDtos.CheckInResponse> checkIns(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return checkInService.listBetween(from, to);
    }

    @PostMapping("/subscriptions")
    @ResponseStatus(HttpStatus.CREATED)
    public ReceptionDtos.SubscriptionResponse createSubscription(
            @Valid @RequestBody ReceptionDtos.CreateSubscriptionRequest request) {
        return subscriptionService.create(request);
    }

    @PostMapping("/subscriptions/{id}/renew")
    public ReceptionDtos.SubscriptionResponse renewSubscription(
            @PathVariable Long id,
            @RequestParam(required = false) PaymentMethodType method,
            @RequestParam(required = false) String reference) {
        return subscriptionService.renew(id, method, reference);
    }

    @PostMapping("/subscriptions/{id}/cancel")
    public ReceptionDtos.SubscriptionResponse cancelSubscription(@PathVariable Long id) {
        return subscriptionService.cancel(id);
    }

    @GetMapping("/members/{userId}/subscriptions")
    public List<ReceptionDtos.SubscriptionResponse> memberSubscriptions(@PathVariable Long userId) {
        return subscriptionService.listByUser(userId);
    }

    @GetMapping("/members/{userId}/active-subscription")
    public ReceptionDtos.SubscriptionResponse activeSubscription(@PathVariable Long userId) {
        return subscriptionService.activeForUser(userId);
    }

    @PostMapping("/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public ReceptionDtos.BookingResponse bookForMember(
            @Valid @RequestBody ReceptionDtos.CreateBookingRequest request) {
        return bookingService.bookForMember(request);
    }

    @PostMapping("/bookings/{id}/cancel")
    public ReceptionDtos.BookingResponse cancelBooking(@PathVariable Long id) {
        return bookingService.cancel(id);
    }

    @GetMapping("/members/{userId}/bookings")
    public List<ReceptionDtos.BookingResponse> memberBookings(@PathVariable Long userId) {
        return bookingService.listByUser(userId);
    }

    @GetMapping("/sessions")
    public List<SessionDtos.SessionResponse> sessions(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return sessionService.list(from, to);
    }

    @GetMapping("/plans")
    public List<AdminDtos.PlanResponse> plans() {
        return planService.list();
    }
}
