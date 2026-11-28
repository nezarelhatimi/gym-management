package com.gym.management.repository;

import com.gym.management.model.Booking;
import com.gym.management.model.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    long countBySessionIdAndStatus(Long sessionId, BookingStatus status);

    boolean existsBySessionIdAndUserIdAndStatus(Long sessionId, Long userId, BookingStatus status);

    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Booking> findBySessionId(Long sessionId);
}
