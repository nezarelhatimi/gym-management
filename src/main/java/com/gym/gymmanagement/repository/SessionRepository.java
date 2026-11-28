package com.gym.gymmanagement.repository;

import com.gym.gymmanagement.model.Session;
import com.gym.gymmanagement.model.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface SessionRepository extends JpaRepository<Session, Long> {
    List<Session> findByStatus(SessionStatus status);
    List<Session> findByStartTimeAfter(LocalDateTime dateTime);
    List<Session> findByCoachProfileId(Long coachProfileId);
}