
package com.gym.management.service;

import com.gym.management.dto.SessionDtos;
import com.gym.management.exception.BusinessException;
import com.gym.management.exception.NotFoundException;
import com.gym.management.model.CoachProfile;
import com.gym.management.model.Room;
import com.gym.management.model.Session;
import com.gym.management.model.Sport;
import com.gym.management.model.enums.HistoryAction;
import com.gym.management.repository.CoachProfileRepository;
import com.gym.management.repository.RoomRepository;
import com.gym.management.repository.SessionRepository;
import com.gym.management.repository.SportRepository;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SessionService {

    private final SessionRepository sessionRepository;
    private final SportRepository sportRepository;
    private final RoomRepository roomRepository;
    private final CoachProfileRepository coachProfileRepository;
    private final AuditLogService auditLogService;

    public SessionService(
            SessionRepository sessionRepository,
            SportRepository sportRepository,
            RoomRepository roomRepository,
            CoachProfileRepository coachProfileRepository,
            AuditLogService auditLogService) {

        this.sessionRepository = sessionRepository;
        this.sportRepository = sportRepository;
        this.roomRepository = roomRepository;
        this.coachProfileRepository = coachProfileRepository;
        this.auditLogService = auditLogService;
    }

    // 1. List sessions
    @Transactional(readOnly = true)
    public List<SessionDtos.SessionResponse> list(
            LocalDateTime from,
            LocalDateTime to) {

        List<Session> sessions;

        if (from != null && to != null) {

            if (to.isBefore(from)) {
                throw new BusinessException(
                        "End date must be after start date");
            }

            sessions = sessionRepository
                    .findByStartTimeBetweenOrderByStartTime(from, to);

        } else {

            sessions = sessionRepository.findAll(
                    Sort.by(Sort.Direction.ASC, "startTime"));
        }

        return sessions.stream()
                .map(SessionDtos.SessionResponse::from)
                .toList();
    }

    // 2. Create a session
    @Transactional
    public SessionDtos.SessionResponse create(
            SessionDtos.SessionRequest request) {

        // Validate session dates
        if (!request.endTime().isAfter(request.startTime())) {
            throw new BusinessException(
                    "Session end time must be after start time");
        }

        if (request.startTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException(
                    "Cannot create a session in the past");
        }

        // Find sport
        Sport sport = sportRepository.findById(request.sportId())
                .orElseThrow(() ->
                        new NotFoundException("Sport not found"));

        if (!sport.isActive()) {
            throw new BusinessException("Sport is inactive");
        }

        // Find room
        Room room = roomRepository.findById(request.roomId())
                .orElseThrow(() ->
                        new NotFoundException("Room not found"));

        if (!room.isActive()) {
            throw new BusinessException("Room is inactive");
        }

        // Check room capacity
        if (!room.hasCapacityFor(request.capacity())) {
            throw new BusinessException(
                    "Room capacity is insufficient");
        }

        // Check room scheduling conflict
        boolean roomConflict =
                sessionRepository
                        .existsByRoomIdAndStartTimeLessThanAndEndTimeGreaterThan(
                                room.getId(),
                                request.endTime(),
                                request.startTime());

        if (roomConflict) {
            throw new BusinessException(
                    "Room is already occupied at this time");
        }

        // Find and validate coach
        CoachProfile coach = null;

        if (request.coachId() != null) {

            coach = resolveCoach(request.coachId());

            if (!coach.canTeach(sport)) {
                throw new BusinessException(
                        "Coach does not teach this sport");
            }

            if (!coach.isAvailableBetween(
                    request.startTime(),
                    request.endTime())) {

                throw new BusinessException(
                        "Coach is not available at this time");
            }

            // Check coach scheduling conflict
            boolean coachConflict =
                    sessionRepository
                            .existsByCoachIdAndStartTimeLessThanAndEndTimeGreaterThan(
                                    coach.getId(),
                                    request.endTime(),
                                    request.startTime());

            if (coachConflict) {
                throw new BusinessException(
                        "Coach already has another session at this time");
            }
        }

        // Create session
        Session session = new Session(
                sport,
                room,
                coach,
                request.startTime(),
                request.endTime(),
                request.capacity()
        );

        // Set title received from DTO
        session.setTitle(request.title());

        // Save session
        sessionRepository.save(session);

        // Record history
        auditLogService.log(
                HistoryAction.SESSION_CREATED,
                null,
                "Session created: " + request.title(),
                "Session",
                session.getId()
        );

        return SessionDtos.SessionResponse.from(session);
    }

    // 3. Cancel session
    @Transactional
    public SessionDtos.SessionResponse cancel(Long id) {

        Session session = findSession(id);

        session.cancel();

        sessionRepository.save(session);

        auditLogService.log(
                HistoryAction.SESSION_CANCELLED,
                null,
                "Session cancelled: " + session.getTitle(),
                "Session",
                session.getId()
        );

        return SessionDtos.SessionResponse.from(session);
    }

    // 4. Complete session
    @Transactional
    public SessionDtos.SessionResponse complete(Long id) {

        Session session = findSession(id);

        session.complete();

        sessionRepository.save(session);

        return SessionDtos.SessionResponse.from(session);
    }

    // 5. Resolve coach using profile ID or user ID
    private CoachProfile resolveCoach(Long coachId) {

        return coachProfileRepository.findById(coachId)
                .or(() -> coachProfileRepository.findByUserId(coachId))
                .orElseThrow(() ->
                        new NotFoundException(
                                "Coach not found: " + coachId));
    }

    // 6. Find session by ID
    private Session findSession(Long id) {

        return sessionRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Session not found: " + id));
    }
}
