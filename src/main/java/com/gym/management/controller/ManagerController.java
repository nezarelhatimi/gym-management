package com.gym.management.controller;

import com.gym.management.dto.AdminDtos;
import com.gym.management.dto.AuditDtos;
import com.gym.management.dto.SessionDtos;
import com.gym.management.model.enums.HistoryAction;
import com.gym.management.model.enums.Role;
import com.gym.management.service.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/manager")
@Tag(name = "Administration", description = "Sports, salles, formules, utilisateurs, coachs, séances et journal d'audit")
public class ManagerController {

    private final SportService sportService;
    private final RoomService roomService;
    private final SubscriptionPlanService planService;
    private final UserService userService;
    private final SessionService sessionService;
    private final AuditLogService auditLogService;

    public ManagerController(SportService sportService,
                             RoomService roomService,
                             SubscriptionPlanService planService,
                             UserService userService,
                             SessionService sessionService,
                             AuditLogService auditLogService) {
        this.sportService = sportService;
        this.roomService = roomService;
        this.planService = planService;
        this.userService = userService;
        this.sessionService = sessionService;
        this.auditLogService = auditLogService;
    }

    @GetMapping("/sports")
    public List<AdminDtos.SportResponse> sports() {
        return sportService.list();
    }

    @GetMapping("/sports/{id}")
    public AdminDtos.SportResponse sport(@PathVariable Long id) {
        return sportService.get(id);
    }

    @PostMapping("/sports")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminDtos.SportResponse createSport(@Valid @RequestBody AdminDtos.SportRequest request) {
        return sportService.create(request);
    }

    @PutMapping("/sports/{id}")
    public AdminDtos.SportResponse updateSport(@PathVariable Long id,
                                               @Valid @RequestBody AdminDtos.SportRequest request) {
        return sportService.update(id, request);
    }

    @DeleteMapping("/sports/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateSport(@PathVariable Long id) {
        sportService.deactivate(id);
    }

    @GetMapping("/rooms")
    public List<AdminDtos.RoomResponse> rooms() {
        return roomService.list();
    }

    @GetMapping("/rooms/{id}")
    public AdminDtos.RoomResponse room(@PathVariable Long id) {
        return roomService.get(id);
    }

    @PostMapping("/rooms")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminDtos.RoomResponse createRoom(@Valid @RequestBody AdminDtos.RoomRequest request) {
        return roomService.create(request);
    }

    @PutMapping("/rooms/{id}")
    public AdminDtos.RoomResponse updateRoom(@PathVariable Long id,
                                             @Valid @RequestBody AdminDtos.RoomRequest request) {
        return roomService.update(id, request);
    }

    @DeleteMapping("/rooms/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateRoom(@PathVariable Long id) {
        roomService.deactivate(id);
    }

    @GetMapping("/plans")
    public List<AdminDtos.PlanResponse> plans() {
        return planService.list();
    }

    @GetMapping("/plans/{id}")
    public AdminDtos.PlanResponse plan(@PathVariable Long id) {
        return planService.get(id);
    }

    @PostMapping("/plans")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminDtos.PlanResponse createPlan(@Valid @RequestBody AdminDtos.PlanRequest request) {
        return planService.create(request);
    }

    @PutMapping("/plans/{id}")
    public AdminDtos.PlanResponse updatePlan(@PathVariable Long id,
                                             @Valid @RequestBody AdminDtos.PlanRequest request) {
        return planService.update(id, request);
    }

    @DeleteMapping("/plans/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivatePlan(@PathVariable Long id) {
        planService.deactivate(id);
    }

    @GetMapping("/users")
    public List<AdminDtos.UserResponse> users(@RequestParam(required = false) Role role) {
        return userService.list(role);
    }

    @GetMapping("/users/{id}")
    public AdminDtos.UserResponse user(@PathVariable Long id) {
        return userService.get(id);
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminDtos.UserResponse createUser(@Valid @RequestBody AdminDtos.CreateUserRequest request) {
        return userService.create(request);
    }

    @PutMapping("/users/{id}")
    public AdminDtos.UserResponse updateUser(@PathVariable Long id,
                                             @Valid @RequestBody AdminDtos.UpdateUserRequest request) {
        return userService.update(id, request);
    }

    @PutMapping("/users/{id}/roles")
    public AdminDtos.UserResponse updateRoles(@PathVariable Long id, @RequestBody Set<Role> roles) {
        return userService.updateRoles(id, roles);
    }

    @PostMapping("/users/{id}/coach-profile")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminDtos.CoachProfileResponse createCoachProfile(
            @PathVariable Long id,
            @RequestBody AdminDtos.CoachProfileRequest request) {
        return userService.createCoachProfile(id, request);
    }

    @GetMapping("/coaches")
    public List<AdminDtos.CoachProfileResponse> coaches() {
        return userService.listCoaches();
    }

    @GetMapping("/sessions")
    public List<SessionDtos.SessionResponse> sessions(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return sessionService.list(from, to);
    }

    @PostMapping("/sessions")
    @ResponseStatus(HttpStatus.CREATED)
    public SessionDtos.SessionResponse createSession(@Valid @RequestBody SessionDtos.SessionRequest request) {
        return sessionService.create(request);
    }

    @PostMapping("/sessions/{id}/cancel")
    public SessionDtos.SessionResponse cancelSession(@PathVariable Long id) {
        return sessionService.cancel(id);
    }

    @PostMapping("/sessions/{id}/complete")
    public SessionDtos.SessionResponse completeSession(@PathVariable Long id) {
        return sessionService.complete(id);
    }

    @GetMapping("/audit-logs")
    public List<AuditDtos.AuditLogResponse> auditLogs(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) HistoryAction action,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return auditLogService.find(userId, action, from, to);
    }
}
