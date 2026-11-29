
package com.gym.management.scheduler;

import com.gym.management.model.Session;
import com.gym.management.model.enums.SessionStatus;
import com.gym.management.repository.SessionRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class SessionScheduler {

    private final SessionRepository sessionRepository;

    public SessionScheduler(SessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    /**
     * Automatically completes sessions whose end time has passed.
     * Runs every minute.
     */
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void completeFinishedSessions() {

        LocalDateTime now = LocalDateTime.now();

        List<Session> sessions = sessionRepository.findAll()
                .stream()
                .filter(session ->
                        session.getStatus() == SessionStatus.SCHEDULED)
                .filter(session ->
                        !session.getEndTime().isAfter(now))
                .toList();

        for (Session session : sessions) {
            session.complete();
        }

        if (!sessions.isEmpty()) {
            sessionRepository.saveAll(sessions);

            System.out.println(
                    sessions.size() +
                            " session(s) automatically completed."
            );
        }
    }
}
