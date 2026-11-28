package com.gym.management.repository;

import com.gym.management.model.CheckIn;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CheckInRepository extends JpaRepository<CheckIn, Long> {

    Optional<CheckIn> findFirstByUserIdAndCheckOutTimeIsNullOrderByCheckInTimeDesc(Long userId);

    List<CheckIn> findByUserIdOrderByCheckInTimeDesc(Long userId);

    List<CheckIn> findByCheckInTimeBetweenOrderByCheckInTimeDesc(LocalDateTime from, LocalDateTime to);

    List<CheckIn> findByCheckOutTimeIsNullOrderByCheckInTimeDesc();
}
