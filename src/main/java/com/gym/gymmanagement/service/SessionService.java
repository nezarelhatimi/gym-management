package com.gym.gymmanagement.service;

import com.gym.gymmanagement.model.Session;
import com.gym.gymmanagement.model.SessionStatus;
import com.gym.gymmanagement.repository.SessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SessionService {

    private final SessionRepository sessionRepository;

    public List<Session> findAll() { return sessionRepository.findAll(); }

    public List<Session> findUpcoming() {
        return sessionRepository.findByStartTimeAfter(LocalDateTime.now());
    }

    public List<Session> findByCoach(Long coachProfileId) {
        return sessionRepository.findByCoachProfileId(coachProfileId);
    }

    public Session findById(Long id) {
        return sessionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Session not found"));
    }

    public Session save(Session session) { return sessionRepository.save(session); }

    public void cancel(Long id) {
        Session session = findById(id);
        session.setStatus(SessionStatus.CANCELLED);
        sessionRepository.save(session);
    }

    public void complete(Long id) {
        Session session = findById(id);
        session.setStatus(SessionStatus.COMPLETED);
        sessionRepository.save(session);
    }
}