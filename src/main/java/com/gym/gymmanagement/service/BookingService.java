package com.gym.gymmanagement.service;

import com.gym.gymmanagement.model.*;
import com.gym.gymmanagement.repository.BookingRepository;
import com.gym.gymmanagement.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final SubscriptionRepository subscriptionRepository;

    public List<Booking> findByUser(Long userId) {
        return bookingRepository.findByUserId(userId);
    }

    public List<Booking> findBySession(Long sessionId) {
        return bookingRepository.findBySessionId(sessionId);
    }

    public Booking book(User user, Session session) {
        if (bookingRepository.existsByUserIdAndSessionId(user.getId(), session.getId())) {
            throw new RuntimeException("Already booked");
        }
        if (session.availableSpots() <= 0) {
            throw new RuntimeException("Session is full");
        }
        Subscription sub = subscriptionRepository.findByUserIdAndStatus(
            user.getId(), SubscriptionStatus.ACTIVE)
            .orElseThrow(() -> new RuntimeException("No active subscription"));

        if (!sub.covers(session)) {
            throw new RuntimeException("Subscription does not cover this session");
        }

        Booking booking = Booking.builder()
            .user(user)
            .session(session)
            .subscription(sub)
            .status(BookingStatus.CONFIRMED)
            .build();
        return bookingRepository.save(booking);
    }

    public void cancel(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new RuntimeException("Booking not found"));
        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
    }
}