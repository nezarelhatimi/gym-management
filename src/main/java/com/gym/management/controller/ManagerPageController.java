package com.gym.management.controller;

import com.gym.management.dto.AdminDtos;
import com.gym.management.dto.SessionDtos;
import com.gym.management.model.enums.HistoryAction;
import com.gym.management.model.enums.Role;
import com.gym.management.service.AuditLogService;
import com.gym.management.service.RoomService;
import com.gym.management.service.SessionService;
import com.gym.management.service.SportService;
import com.gym.management.service.SubscriptionPlanService;
import com.gym.management.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/manager")
public class ManagerPageController {

    private final SportService sportService;
    private final RoomService roomService;
    private final SubscriptionPlanService planService;
    private final UserService userService;
    private final SessionService sessionService;
    private final AuditLogService auditLogService;

    public ManagerPageController(SportService sportService,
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

    @GetMapping
    public String page(@RequestParam(required = false) HistoryAction auditAction,
                       @RequestParam(required = false) Long auditUserId,
                       Model model) {
        model.addAttribute("sports", sportService.list());
        model.addAttribute("rooms", roomService.list());
        model.addAttribute("plans", planService.list());
        model.addAttribute("users", userService.list(null));
        model.addAttribute("coaches", userService.listCoaches());
        model.addAttribute("sessions", sessionService.list(null, null));
        model.addAttribute("auditLogs", auditLogService.find(auditUserId, auditAction, null, null));
        model.addAttribute("historyActions", HistoryAction.values());
        model.addAttribute("roles", Role.values());
        model.addAttribute("auditAction", auditAction);
        model.addAttribute("auditUserId", auditUserId);
        return "manager/index";
    }

    @PostMapping("/sports")
    public String createSport(@RequestParam String name,
                              @RequestParam(required = false) String description,
                              RedirectAttributes redirect) {
        try {
            sportService.create(new AdminDtos.SportRequest(name, description, true));
            redirect.addFlashAttribute("message", "Sport ajouté");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/manager";
    }

    @PostMapping("/sports/{id}/deactivate")
    public String deactivateSport(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            sportService.deactivate(id);
            redirect.addFlashAttribute("message", "Sport désactivé");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/manager";
    }

    @PostMapping("/rooms")
    public String createRoom(@RequestParam String name,
                             @RequestParam(required = false) String type,
                             @RequestParam int capacity,
                             RedirectAttributes redirect) {
        try {
            roomService.create(new AdminDtos.RoomRequest(name, type, capacity, true));
            redirect.addFlashAttribute("message", "Salle ajoutée");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/manager";
    }

    @PostMapping("/rooms/{id}/deactivate")
    public String deactivateRoom(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            roomService.deactivate(id);
            redirect.addFlashAttribute("message", "Salle désactivée");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/manager";
    }

    @PostMapping("/plans")
    public String createPlan(@RequestParam String name,
                             @RequestParam(required = false) String description,
                             @RequestParam BigDecimal price,
                             @RequestParam int durationMonths,
                             @RequestParam(name = "sportIds", required = false) List<Long> sportIds,
                             RedirectAttributes redirect) {
        try {
            planService.create(new AdminDtos.PlanRequest(
                    name, description, price, durationMonths, true, toSet(sportIds)));
            redirect.addFlashAttribute("message", "Formule ajoutée");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/manager";
    }

    @PostMapping("/plans/{id}/deactivate")
    public String deactivatePlan(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            planService.deactivate(id);
            redirect.addFlashAttribute("message", "Formule désactivée");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/manager";
    }

    @PostMapping("/users")
    public String createUser(@RequestParam String firstName,
                             @RequestParam String lastName,
                             @RequestParam String email,
                             @RequestParam String password,
                             @RequestParam(required = false) String phone,
                             @RequestParam(name = "roles", required = false) List<Role> roles,
                             RedirectAttributes redirect) {
        try {
            userService.create(new AdminDtos.CreateUserRequest(
                    firstName, lastName, email, password, phone,
                    roles == null || roles.isEmpty() ? Set.of(Role.VISITOR) : new HashSet<>(roles)));
            redirect.addFlashAttribute("message", "Utilisateur créé");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/manager";
    }

    @PostMapping("/users/{id}/roles")
    public String updateRoles(@PathVariable Long id,
                              @RequestParam(name = "roles", required = false) List<Role> roles,
                              RedirectAttributes redirect) {
        try {
            userService.updateRoles(id, roles == null ? Set.of() : new HashSet<>(roles));
            redirect.addFlashAttribute("message", "Rôles mis à jour");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/manager";
    }

    @PostMapping("/coaches")
    public String createCoach(@RequestParam Long userId,
                              @RequestParam(required = false) String bio,
                              @RequestParam(required = false) String certification,
                              @RequestParam(name = "sportIds", required = false) List<Long> sportIds,
                              RedirectAttributes redirect) {
        try {
            userService.createCoachProfile(userId,
                    new AdminDtos.CoachProfileRequest(bio, certification, toSet(sportIds)));
            redirect.addFlashAttribute("message", "Profil coach créé");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/manager";
    }

    @PostMapping("/sessions")
    public String createSession(@RequestParam String title,
                                @RequestParam Long sportId,
                                @RequestParam Long roomId,
                                @RequestParam(required = false) Long coachId,
                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
                                @RequestParam int capacity,
                                RedirectAttributes redirect) {
        try {
            sessionService.create(new SessionDtos.SessionRequest(
                    title, sportId, roomId, coachId, startTime, endTime, capacity));
            redirect.addFlashAttribute("message", "Séance créée");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/manager";
    }

    @PostMapping("/sessions/{id}/cancel")
    public String cancelSession(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            sessionService.cancel(id);
            redirect.addFlashAttribute("message", "Séance annulée");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/manager";
    }

    @PostMapping("/sessions/{id}/complete")
    public String completeSession(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            sessionService.complete(id);
            redirect.addFlashAttribute("message", "Séance clôturée");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/manager";
    }

    private Set<Long> toSet(List<Long> values) {
        return values == null ? Set.of() : new HashSet<>(values);
    }
}
