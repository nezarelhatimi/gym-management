package com.gym.management.service;

import com.gym.management.dto.ReportDtos;
import com.gym.management.dto.StaffDtos;
import com.gym.management.exception.BusinessException;
import com.gym.management.exception.NotFoundException;
import com.gym.management.model.CoachProfile;
import com.gym.management.model.WorkAttendance;
import com.gym.management.model.enums.HistoryAction;
import com.gym.management.repository.CoachProfileRepository;
import com.gym.management.repository.WorkAttendanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class WorkAttendanceService {

    private final WorkAttendanceRepository workAttendanceRepository;
    private final CoachProfileRepository coachProfileRepository;
    private final AuditLogService auditLogService;

    public WorkAttendanceService(WorkAttendanceRepository workAttendanceRepository,
                                 CoachProfileRepository coachProfileRepository,
                                 AuditLogService auditLogService) {
        this.workAttendanceRepository = workAttendanceRepository;
        this.coachProfileRepository = coachProfileRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public StaffDtos.WorkAttendanceResponse checkIn(Long coachId) {
        CoachProfile coach = resolveCoach(coachId);
        workAttendanceRepository
                .findFirstByCoachIdAndCheckOutTimeIsNullOrderByCheckInTimeDesc(coach.getId())
                .ifPresent(open -> {
                    throw new BusinessException("Coach already has an open work attendance");
                });

        WorkAttendance attendance = new WorkAttendance(coach, LocalDateTime.now());
        workAttendanceRepository.save(attendance);
        auditLogService.log(HistoryAction.WORK_CHECK_IN, coach.getUser(),
                "Work check-in for " + coach.getUser().getFullName(),
                "WorkAttendance", attendance.getId());
        return toResponse(attendance);
    }

    @Transactional
    public StaffDtos.WorkAttendanceResponse checkOut(Long attendanceId) {
        WorkAttendance attendance = workAttendanceRepository.findById(attendanceId)
                .orElseThrow(() -> new NotFoundException("Work attendance not found: " + attendanceId));
        if (!attendance.isOpen()) {
            throw new BusinessException("Work attendance is already closed");
        }
        attendance.checkOut();
        workAttendanceRepository.save(attendance);
        auditLogService.log(HistoryAction.WORK_CHECK_OUT, attendance.getCoach().getUser(),
                "Work check-out for " + attendance.getCoach().getUser().getFullName(),
                "WorkAttendance", attendance.getId());
        return toResponse(attendance);
    }

    @Transactional(readOnly = true)
    public List<StaffDtos.WorkAttendanceResponse> list(Long coachId, LocalDateTime from, LocalDateTime to) {
        List<WorkAttendance> records;
        if (coachId != null) {
            Long profileId = resolveCoach(coachId).getId();
            if (from != null && to != null) {
                records = workAttendanceRepository
                        .findByCoachIdAndCheckInTimeBetweenOrderByCheckInTimeDesc(profileId, from, to);
            } else {
                records = workAttendanceRepository.findByCoachIdOrderByCheckInTimeDesc(profileId);
            }
        } else if (from != null && to != null) {
            records = workAttendanceRepository.findByCheckInTimeBetweenOrderByCheckInTimeDesc(from, to);
        } else {
            records = workAttendanceRepository.findAll();
        }
        return records.stream()
                .sorted(Comparator.comparing(WorkAttendance::getCheckInTime).reversed())
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StaffDtos.WorkAttendanceResponse> openShifts() {
        return workAttendanceRepository.findByCheckOutTimeIsNullOrderByCheckInTimeDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReportDtos.StaffHoursReport report(LocalDateTime from, LocalDateTime to) {
        LocalDateTime start = from != null ? from : LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime end = to != null ? to : LocalDateTime.now();

        List<WorkAttendance> records = workAttendanceRepository
                .findByCheckInTimeBetweenOrderByCheckInTimeDesc(start, end);

        Map<Long, List<WorkAttendance>> grouped = new LinkedHashMap<>();
        for (WorkAttendance record : records) {
            grouped.computeIfAbsent(record.getCoach().getId(), id -> new java.util.ArrayList<>()).add(record);
        }

        List<ReportDtos.StaffHoursRow> rows = grouped.entrySet().stream()
                .map(entry -> {
                    List<WorkAttendance> shifts = entry.getValue();
                    double hours = shifts.stream().mapToDouble(WorkAttendance::getHours).sum();
                    String coachName = shifts.get(0).getCoach().getUser().getFullName();
                    return new ReportDtos.StaffHoursRow(
                            entry.getKey(),
                            coachName,
                            round(hours),
                            shifts.size());
                })
                .sorted(Comparator.comparingDouble(ReportDtos.StaffHoursRow::totalHours).reversed())
                .toList();

        double totalHours = rows.stream().mapToDouble(ReportDtos.StaffHoursRow::totalHours).sum();
        return new ReportDtos.StaffHoursReport(start, end, round(totalHours), records.size(), rows);
    }

    private CoachProfile resolveCoach(Long coachId) {
        return coachProfileRepository.findById(coachId)
                .or(() -> coachProfileRepository.findByUserId(coachId))
                .orElseThrow(() -> new NotFoundException("Coach not found: " + coachId));
    }

    private StaffDtos.WorkAttendanceResponse toResponse(WorkAttendance attendance) {
        CoachProfile coach = attendance.getCoach();
        return new StaffDtos.WorkAttendanceResponse(
                attendance.getId(),
                coach.getId(),
                coach.getUser().getFullName(),
                attendance.getCheckInTime(),
                attendance.getCheckOutTime(),
                round(attendance.getHours()),
                attendance.isOpen());
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
