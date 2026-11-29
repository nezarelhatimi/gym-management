package com.gym.management.controller;

import com.gym.management.dto.ReceptionDtos;
import com.gym.management.model.User;
import com.gym.management.model.enums.SessionStatus;
import com.gym.management.repository.UserRepository;
import com.gym.management.service.BookingService;
import com.gym.management.service.CheckInService;
import com.gym.management.service.SessionService;
import com.gym.management.service.SubscriptionService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/member")
public class MemberPageController {

    private final SessionService sessionService;
    private final BookingService bookingService;
    private final CheckInService checkInService;
    private final SubscriptionService subscriptionService;
    private final UserRepository userRepository;

    public MemberPageController(SessionService sessionService,
                                BookingService bookingService,
                                CheckInService checkInService,
                                SubscriptionService subscriptionService,
                                UserRepository userRepository) {
        this.sessionService = sessionService;
        this.bookingService = bookingService;
        this.checkInService = checkInService;
        this.subscriptionService = subscriptionService;
        this.userRepository = userRepository;
    }

    @GetMapping("/sessions")
    public String sessions(Model model, Authentication authentication) {
        LocalDateTime now = LocalDateTime.now();
        User user = currentUser(authentication);
        model.addAttribute("sessions", sessionService.list(null, null).stream()
                .filter(session -> session.status() == SessionStatus.SCHEDULED)
                .filter(session -> session.startTime().isAfter(now))
                .toList());
        model.addAttribute("myBookings", bookingService.listByUser(user.getId()));
        model.addAttribute("mySubscriptions", subscriptionService.listByUser(user.getId()));
        return "member/sessions";
    }

    @PostMapping("/sessions/{id}/book")
    public String book(@PathVariable Long id,
                       Authentication authentication,
                       RedirectAttributes redirect) {
        try {
            User user = currentUser(authentication);
            bookingService.bookForMember(new ReceptionDtos.CreateBookingRequest(user.getId(), id));
            redirect.addFlashAttribute("message", "Réservation confirmée");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/member/sessions";
    }

    @GetMapping("/bookings")
    public String bookings(Model model, Authentication authentication) {
        User user = currentUser(authentication);
        model.addAttribute("bookings", bookingService.listByUser(user.getId()));
        return "member/bookings";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancelBooking(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            bookingService.cancel(id);
            redirect.addFlashAttribute("message", "Réservation annulée");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/member/bookings";
    }

    @GetMapping("/checkins")
    public String checkIns(Model model, Authentication authentication) {
        User user = currentUser(authentication);
        model.addAttribute("checkIns", checkInService.listByUser(user.getId()));
        return "member/checkins";
    }

    @PostMapping("/checkins/entry")
    public String checkIn(Authentication authentication, RedirectAttributes redirect) {
        try {
            User user = currentUser(authentication);
            checkInService.checkInMember(user.getId());
            redirect.addFlashAttribute("message", "Entrée enregistrée");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/member/checkins";
    }

    @PostMapping("/checkins/exit")
    public String checkOut(Authentication authentication, RedirectAttributes redirect) {
        try {
            User user = currentUser(authentication);
            checkInService.checkOutMember(user.getId());
            redirect.addFlashAttribute("message", "Sortie enregistrée");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/member/checkins";
    }

    private User currentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));
    }
}
