
package com.gym.management.controller;

import com.gym.management.dto.ReceptionDtos;
import com.gym.management.exception.BusinessException;
import com.gym.management.exception.NotFoundException;
import com.gym.management.model.User;
import com.gym.management.model.enums.Role;
import com.gym.management.repository.UserRepository;
import com.gym.management.service.CheckInService;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/member/check-ins")
@Tag(name = "Check-in membre", description = "Entrées et sorties du membre connecté")
public class CheckInController {

    private final CheckInService checkInService;
    private final UserRepository userRepository;

    public CheckInController(
            CheckInService checkInService,
            UserRepository userRepository) {

        this.checkInService = checkInService;
        this.userRepository = userRepository;
    }

    // Retrieve the authenticated member
    private User getCurrentMember(Principal principal) {

        if (principal == null) {
            throw new BusinessException("User must be authenticated");
        }

        User user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() ->
                        new NotFoundException("Authenticated user not found"));

        if (!user.isActive() || !user.hasRole(Role.MEMBER)) {
            throw new BusinessException(
                    "Access denied: member account required");
        }

        return user;
    }

    // Record the member's entrance
    @PostMapping("/entry")
    @ResponseStatus(HttpStatus.CREATED)
    public ReceptionDtos.CheckInResponse checkIn(
            Principal principal) {

        User member = getCurrentMember(principal);

        return checkInService.checkInMember(member.getId());
    }

    // Record the member's exit
    @PostMapping("/exit")
    public ReceptionDtos.CheckInResponse checkOut(
            Principal principal) {

        User member = getCurrentMember(principal);

        return checkInService.checkOutMember(member.getId());
    }

    // Display the member's access history
    @GetMapping("/history")
    public List<ReceptionDtos.CheckInResponse> getMyHistory(
            Principal principal) {

        User member = getCurrentMember(principal);

        return checkInService.listByUser(member.getId());
    }
}
