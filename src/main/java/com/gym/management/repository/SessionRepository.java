package com.gym.management.repository;

import com.gym.management.model.Session;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface SessionRepository extends JpaRepository<Session, Long> {

    List<Session> findByStartTimeBetweenOrderByStartTime(LocalDateTime from, LocalDateTime to);

    List<Session> findByCoachIdOrderByStartTimeDesc(Long coachId);
}
