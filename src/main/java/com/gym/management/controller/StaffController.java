package com.gym.management.controller;

import com.gym.management.dto.ReportDtos;
import com.gym.management.dto.StaffDtos;
import com.gym.management.service.WorkAttendanceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/staff")
@Tag(name = "Personnel", description = "Pointage et rapports des heures de travail du personnel")
public class StaffController {

    private final WorkAttendanceService workAttendanceService;

    public StaffController(WorkAttendanceService workAttendanceService) {
        this.workAttendanceService = workAttendanceService;
    }

    @PostMapping("/work/check-in")
    @ResponseStatus(HttpStatus.CREATED)
    public StaffDtos.WorkAttendanceResponse checkIn(@Valid @RequestBody StaffDtos.WorkCheckInRequest request) {
        return workAttendanceService.checkIn(request.coachId());
    }

    @PostMapping("/work/{id}/check-out")
    public StaffDtos.WorkAttendanceResponse checkOut(@PathVariable Long id) {
        return workAttendanceService.checkOut(id);
    }

    @GetMapping("/work")
    public List<StaffDtos.WorkAttendanceResponse> list(
            @RequestParam(required = false) Long coachId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return workAttendanceService.list(coachId, from, to);
    }

    @GetMapping("/work/open")
    public List<StaffDtos.WorkAttendanceResponse> openShifts() {
        return workAttendanceService.openShifts();
    }

    @GetMapping("/work/report")
    public ReportDtos.StaffHoursReport report(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return workAttendanceService.report(from, to);
    }
}
