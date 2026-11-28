package com.gym.management.repository;

import com.gym.management.model.WorkAttendance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface WorkAttendanceRepository extends JpaRepository<WorkAttendance, Long> {

    Optional<WorkAttendance> findFirstByCoachIdAndCheckOutTimeIsNullOrderByCheckInTimeDesc(Long coachId);

    List<WorkAttendance> findByCoachIdOrderByCheckInTimeDesc(Long coachId);

    List<WorkAttendance> findByCoachIdAndCheckInTimeBetweenOrderByCheckInTimeDesc(
            Long coachId, LocalDateTime from, LocalDateTime to);

    List<WorkAttendance> findByCheckInTimeBetweenOrderByCheckInTimeDesc(LocalDateTime from, LocalDateTime to);

    List<WorkAttendance> findByCheckOutTimeIsNullOrderByCheckInTimeDesc();
}
