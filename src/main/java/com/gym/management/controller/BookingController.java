
package com.gym.management.controller;

import com.gym.management.dto.ReceptionDtos;
import com.gym.management.exception.BusinessException;
import com.gym.management.exception.NotFoundException;
import com.gym.management.model.Booking;
import com.gym.management.model.User;
import com.gym.management.model.enums.Role;
import com.gym.management.repository.BookingRepository;
import com.gym.management.repository.UserRepository;
import com.gym.management.service.BookingService;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/member/bookings")
@Tag(name = "Réservations membre", description = "Réservation et annulation des séances par le membre connecté")
public class BookingController {

    private final BookingService bookingService;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;

    public BookingController(
            BookingService bookingService,
            UserRepository userRepository,
            BookingRepository bookingRepository) {

        this.bookingService = bookingService;
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
    }

    // Get the currently authenticated member
    private User getCurrentMember(Principal principal) {

        if (principal == null) {
            throw new BusinessException("User must be authenticated");
        }

        User user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() ->
                        new NotFoundException("Authenticated user not found"));

        if (!user.isActive() || !user.hasRole(Role.MEMBER)) {
            throw new BusinessException("Access denied: member account required");
        }

        return user;
    }

    // Book a session
    @PostMapping
    public ReceptionDtos.BookingResponse bookSession(
            @RequestParam Long sessionId,
            Principal principal) {

        User member = getCurrentMember(principal);

        ReceptionDtos.CreateBookingRequest request =
                new ReceptionDtos.CreateBookingRequest(
                        member.getId(),
                        sessionId
                );

        return bookingService.bookForMember(request);
    }

    // Cancel one of the member's bookings
    @PostMapping("/{bookingId}/cancel")
    public ReceptionDtos.BookingResponse cancelBooking(
            @PathVariable Long bookingId,
            Principal principal) {

        User member = getCurrentMember(principal);

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new NotFoundException("Booking not found: " + bookingId));

        if (!booking.getUser().getId().equals(member.getId())) {
            throw new BusinessException(
                    "You cannot cancel another member's booking");
        }

        return bookingService.cancel(bookingId);
    }

    // Display the member's booking history
    @GetMapping
    public List<ReceptionDtos.BookingResponse> getMyBookings(
            Principal principal) {

        User member = getCurrentMember(principal);

        return bookingService.listByUser(member.getId());
    }
}
