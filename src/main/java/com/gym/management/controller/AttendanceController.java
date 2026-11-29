
package com.gym.management.controller;

import com.gym.management.model.Attendance;
import com.gym.management.model.enums.AttendanceStatus;
import com.gym.management.service.AttendanceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/coach/attendances")
@Tag(name = "Présences coach", description = "Pointage des coachs et suivi de leurs séances")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    // Request DTO
    public record MarkAttendanceRequest(
            @NotNull AttendanceStatus status,
            Long checkInId
    ) {
    }

    // Mark attendance for a booking
    @PutMapping("/bookings/{bookingId}")
    @ResponseStatus(HttpStatus.OK)
    public Attendance markAttendance(
            @PathVariable Long bookingId,
            @Valid @RequestBody MarkAttendanceRequest request) {

        return attendanceService.markAttendance(
                bookingId,
                request.status(),
                request.checkInId()
        );
    }

    // Get attendance for a booking
    @GetMapping("/bookings/{bookingId}")
    public Attendance getByBooking(@PathVariable Long bookingId) {
        return attendanceService.getByBooking(bookingId);
    }
}
