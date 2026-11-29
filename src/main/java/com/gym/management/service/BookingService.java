
package com.gym.management.service;

import com.gym.management.dto.ReceptionDtos;
import com.gym.management.exception.BusinessException;
import com.gym.management.exception.NotFoundException;
import com.gym.management.model.Attendance;
import com.gym.management.model.Booking;
import com.gym.management.model.Session;
import com.gym.management.model.Subscription;
import com.gym.management.model.User;
import com.gym.management.model.enums.BookingStatus;
import com.gym.management.model.enums.HistoryAction;
import com.gym.management.repository.AttendanceRepository;
import com.gym.management.repository.BookingRepository;
import com.gym.management.repository.SessionRepository;
import com.gym.management.repository.SubscriptionRepository;
import com.gym.management.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final AttendanceRepository attendanceRepository;
    private final AuditLogService auditLogService;

    public BookingService(
            BookingRepository bookingRepository,
            SessionRepository sessionRepository,
            UserRepository userRepository,
            SubscriptionRepository subscriptionRepository,
            AttendanceRepository attendanceRepository,
            AuditLogService auditLogService) {

        this.bookingRepository = bookingRepository;
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.attendanceRepository = attendanceRepository;
        this.auditLogService = auditLogService;
    }

    // Create a booking
    @Transactional
    public ReceptionDtos.BookingResponse bookForMember(
            ReceptionDtos.CreateBookingRequest request) {

        User user = userRepository.findById(request.userId())
                .orElseThrow(() ->
                        new NotFoundException("User not found: " + request.userId()));

        Session session = sessionRepository.findById(request.sessionId())
                .orElseThrow(() ->
                        new NotFoundException("Session not found: " + request.sessionId()));

        if (!session.isBookable()) {
            throw new BusinessException("Session is not bookable");
        }

        if (bookingRepository.existsBySessionIdAndUserIdAndStatus(
                session.getId(), user.getId(), BookingStatus.CONFIRMED)) {
            throw new BusinessException("Member already has a confirmed booking");
        }

        long confirmed = bookingRepository.countBySessionIdAndStatus(
                session.getId(), BookingStatus.CONFIRMED);

        if (confirmed >= session.getCapacity()) {
            throw new BusinessException("Session is full");
        }

        // Find an active subscription that covers this session
        Subscription subscription = subscriptionRepository
                .findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .filter(s -> s.canBook(session))
                .findFirst()
                .orElseThrow(() ->
                        new BusinessException(
                                "No active subscription covers this session"));

        // Create and save booking
        Booking booking = new Booking(session, user, subscription);
        booking.confirm();
        bookingRepository.save(booking);

        // Create attendance record
        Attendance attendance = new Attendance(booking);
        attendanceRepository.save(attendance);

        // Audit history
        auditLogService.log(
                HistoryAction.BOOKING_CONFIRMED,
                user,
                "Booking confirmed for session " + session.getId()
                        + " (" + session.getSport().getName() + ")",
                "Booking",
                booking.getId()
        );

        return toResponse(booking);
    }

    // Cancel a booking
    @Transactional
    public ReceptionDtos.BookingResponse cancel(Long bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new NotFoundException("Booking not found: " + bookingId));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BusinessException("Booking is already cancelled");
        }

        booking.cancel();
        bookingRepository.save(booking);

        auditLogService.log(
                HistoryAction.BOOKING_CANCELLED,
                booking.getUser(),
                "Booking cancelled: " + booking.getId(),
                "Booking",
                booking.getId()
        );

        return toResponse(booking);
    }

    // List bookings of a member
    @Transactional(readOnly = true)
    public List<ReceptionDtos.BookingResponse> listByUser(Long userId) {

        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // List bookings of a session
    @Transactional(readOnly = true)
    public List<ReceptionDtos.BookingResponse> listBySession(Long sessionId) {

        return bookingRepository.findBySessionId(sessionId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Convert Booking entity to DTO
    private ReceptionDtos.BookingResponse toResponse(Booking booking) {

        Session session = booking.getSession();

        return new ReceptionDtos.BookingResponse(
                booking.getId(),
                session.getId(),
                session.getSport().getName(),
                session.getStartTime(),
                booking.getUser().getId(),
                booking.getUser().getFullName(),
                booking.getSubscription() != null
                        ? booking.getSubscription().getId()
                        : null,
                booking.getStatus(),
                booking.getCreatedAt()
        );
    }
}
