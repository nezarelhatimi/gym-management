package com.gym.management.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public final class StaffDtos {

    private StaffDtos() {
    }

    public record WorkCheckInRequest(@NotNull Long coachId) {
    }

    public record WorkAttendanceResponse(
            Long id,
            Long coachId,
            String coachName,
            LocalDateTime checkInTime,
            LocalDateTime checkOutTime,
            double hours,
            boolean open) {
    }

    public record StaffHoursRow(
            Long coachId,
            String coachName,
            double totalHours,
            long shifts) {
    }

    public record StaffHoursReport(
            LocalDateTime from,
            LocalDateTime to,
            double totalHours,
            long totalShifts,
            List<StaffHoursRow> rows) {
    }
}
