package com.gym.gymmanagement.repository;

import com.gym.gymmanagement.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByBookingSessionId(Long sessionId);
}