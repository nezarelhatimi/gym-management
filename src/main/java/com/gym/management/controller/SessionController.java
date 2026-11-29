
package com.gym.management.controller;

import com.gym.management.dto.SessionDtos;
import com.gym.management.model.enums.SessionStatus;
import com.gym.management.service.SessionService;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/member/sessions")
@Tag(name = "Séances membre", description = "Consultation du planning des séances")
public class SessionController {

    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    /**
     * Display upcoming sessions available to members.
     *
     * Optional filters:
     * from = starting date
     * to   = ending date
     */
    @GetMapping
    public List<SessionDtos.SessionResponse> getAvailableSessions(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to) {

        LocalDateTime now = LocalDateTime.now();

        return sessionService.list(from, to)
                .stream()
                .filter(session ->
                        session.status() == SessionStatus.SCHEDULED)
                .filter(session ->
                        session.startTime().isAfter(now))
                .toList();
    }
}
