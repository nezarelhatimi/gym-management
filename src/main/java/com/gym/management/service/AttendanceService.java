
package com.gym.management.service;

import com.gym.management.exception.BusinessException;
import com.gym.management.exception.NotFoundException;
import com.gym.management.model.Attendance;
import com.gym.management.model.Booking;
import com.gym.management.model.CheckIn;
import com.gym.management.model.enums.AttendanceStatus;
import com.gym.management.model.enums.BookingStatus;
import com.gym.management.repository.AttendanceRepository;
import com.gym.management.repository.BookingRepository;
import com.gym.management.repository.CheckInRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final BookingRepository bookingRepository;
    private final CheckInRepository checkInRepository;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            BookingRepository bookingRepository,
            CheckInRepository checkInRepository) {

        this.attendanceRepository = attendanceRepository;
        this.bookingRepository = bookingRepository;
        this.checkInRepository = checkInRepository;
    }

    // Mark a member's attendance for a session
    @Transactional
    public Attendance markAttendance(
            Long bookingId,
            AttendanceStatus status,
            Long checkInId) {

        if (status == null) {
            throw new BusinessException("Attendance status is required");
        }

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new NotFoundException("Booking not found: " + bookingId));

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BusinessException(
                    "Cannot mark attendance for a cancelled booking");
        }

        Attendance attendance = attendanceRepository
                .findByBookingId(bookingId)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Attendance record not found for booking: " + bookingId));

        // A check-in is required for PRESENT or LATE
        if (status == AttendanceStatus.PRESENT
                || status == AttendanceStatus.LATE) {

            if (checkInId == null) {
                throw new BusinessException(
                        "A check-in is required for present or late attendance");
            }

            CheckIn checkIn = checkInRepository.findById(checkInId)
                    .orElseThrow(() ->
                            new NotFoundException(
                                    "Check-in not found: " + checkInId));

            if (!checkIn.getUser().getId().equals(booking.getUser().getId())) {
                throw new BusinessException(
                        "Check-in does not belong to this member");
            }

            attendance.setCheckIn(checkIn);
        } else {
            attendance.setCheckIn(null);
        }

        switch (status) {
            case PRESENT -> attendance.markPresent();
            case ABSENT -> attendance.markAbsent();
            case LATE -> attendance.markLate();
        }

        return attendanceRepository.save(attendance);
    }

    // Find attendance by booking
    @Transactional(readOnly = true)
    public Attendance getByBooking(Long bookingId) {

        return attendanceRepository.findByBookingId(bookingId)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Attendance not found for booking: " + bookingId));
    }
}
