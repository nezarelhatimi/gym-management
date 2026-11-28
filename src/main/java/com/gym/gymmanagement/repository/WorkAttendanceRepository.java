package com.gym.gymmanagement.repository;

import com.gym.gymmanagement.model.WorkAttendance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WorkAttendanceRepository extends JpaRepository<WorkAttendance, Long> {
    List<WorkAttendance> findByStaffId(Long staffId);
}