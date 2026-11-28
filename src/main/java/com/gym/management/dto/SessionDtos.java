package com.gym.management.dto;

import com.gym.management.model.Session;
import com.gym.management.model.enums.SessionStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public final class SessionDtos {

    private SessionDtos() {
    }

    public record SessionRequest(
            @NotNull Long sportId,
            @NotNull Long roomId,
            Long coachId,
            @NotNull LocalDateTime startTime,
            @NotNull LocalDateTime endTime,
            @Min(1) int capacity) {
    }

    public record SessionResponse(
            Long id,
            Long sportId,
            String sportName,
            Long roomId,
            String roomName,
            Long coachId,
            String coachName,
            LocalDateTime startTime,
            LocalDateTime endTime,
            SessionStatus status,
            int capacity,
            int availablePlaces) {

        public static SessionResponse from(Session session) {
            return new SessionResponse(
                    session.getId(),
                    session.getSport().getId(),
                    session.getSport().getName(),
                    session.getRoom().getId(),
                    session.getRoom().getName(),
                    session.getCoach() != null ? session.getCoach().getId() : null,
                    session.getCoach() != null ? session.getCoach().getUser().getFullName() : null,
                    session.getStartTime(),
                    session.getEndTime(),
                    session.getStatus(),
                    session.getCapacity(),
                    session.getAvailablePlaces());
        }
    }
}
