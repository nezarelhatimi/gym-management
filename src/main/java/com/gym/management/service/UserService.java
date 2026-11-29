package com.gym.management.service;

import com.gym.management.dto.AdminDtos;
import com.gym.management.dto.ReceptionDtos;
import com.gym.management.exception.BusinessException;
import com.gym.management.exception.NotFoundException;
import com.gym.management.model.CoachProfile;
import com.gym.management.model.Sport;
import com.gym.management.model.User;
import com.gym.management.model.enums.HistoryAction;
import com.gym.management.model.enums.Role;
import com.gym.management.repository.CoachProfileRepository;
import com.gym.management.repository.SportRepository;
import com.gym.management.repository.UserRepository;
import com.gym.management.util.PasswordHasher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final CoachProfileRepository coachProfileRepository;
    private final SportRepository sportRepository;
    private final AuditLogService auditLogService;

    public UserService(UserRepository userRepository,
                       CoachProfileRepository coachProfileRepository,
                       SportRepository sportRepository,
                       AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.coachProfileRepository = coachProfileRepository;
        this.sportRepository = sportRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Transactional(readOnly = true)
    public List<AdminDtos.UserResponse> list(Role role) {
        List<User> users = role != null
                ? userRepository.findByRolesContaining(role)
                : userRepository.findAll();
        return users.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AdminDtos.UserResponse get(Long id) {
        return toResponse(findUser(id));
    }

    @Transactional
    public AdminDtos.UserResponse create(AdminDtos.CreateUserRequest request) {
        return createUser(request.firstName(), request.lastName(), request.email(),
                request.password(), request.phone(), request.roles());
    }

    @Transactional
    public AdminDtos.UserResponse registerVisitor(ReceptionDtos.RegisterVisitorRequest request) {
        return createUser(request.firstName(), request.lastName(), request.email(),
                request.password(), request.phone(), Set.of(Role.VISITOR));
    }

    @Transactional
    public AdminDtos.UserResponse update(Long id, AdminDtos.UpdateUserRequest request) {
        User user = findUser(id);
        if (request.firstName() != null && !request.firstName().isBlank()) {
            user.setFirstName(request.firstName());
        }
        if (request.lastName() != null && !request.lastName().isBlank()) {
            user.setLastName(request.lastName());
        }
        if (request.phone() != null) {
            user.setPhone(request.phone());
        }
        if (request.active() != null) {
            user.setActive(request.active());
        }
        if (request.roles() != null) {
            user.setRoles(new HashSet<>(request.roles()));
        }
        userRepository.save(user);
        auditLogService.log(HistoryAction.ADMIN_ACTION, user,
                "User updated: " + user.getEmail(), "User", user.getId());
        return toResponse(user);
    }

    @Transactional
    public AdminDtos.UserResponse updateRoles(Long id, Set<Role> roles) {
        User user = findUser(id);
        if (roles == null || roles.isEmpty()) {
            throw new BusinessException("A user must have at least one role");
        }
        user.setRoles(new HashSet<>(roles));
        userRepository.save(user);
        auditLogService.log(HistoryAction.ADMIN_ACTION, user,
                "Roles updated for " + user.getEmail() + ": " + roles, "User", user.getId());
        return toResponse(user);
    }

    @Transactional
    public AdminDtos.CoachProfileResponse createCoachProfile(Long userId,
                                                             AdminDtos.CoachProfileRequest request) {
        User user = findUser(userId);
        if (coachProfileRepository.findByUserId(userId).isPresent()) {
            throw new BusinessException("User already has a coach profile");
        }

        CoachProfile profile = new CoachProfile(user, request.bio(), request.certification());
        if (request.sportIds() != null) {
            Set<Sport> specialties = new HashSet<>();
            for (Long sportId : request.sportIds()) {
                specialties.add(sportRepository.findById(sportId)
                        .orElseThrow(() -> new NotFoundException("Sport not found: " + sportId)));
            }
            profile.setSpecialties(specialties);
        }
        coachProfileRepository.save(profile);
        auditLogService.log(HistoryAction.ADMIN_ACTION, user,
                "Coach profile created for " + user.getFullName(), "CoachProfile", profile.getId());
        return toCoachResponse(profile);
    }

    @Transactional(readOnly = true)
    public List<AdminDtos.CoachProfileResponse> listCoaches() {
        return coachProfileRepository.findAll().stream().map(this::toCoachResponse).toList();
    }

    private AdminDtos.UserResponse createUser(String firstName, String lastName, String email,
                                              String password, String phone, Set<Role> roles) {
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException("Email already used: " + email);
        }
        User user = new User(firstName, lastName, email, PasswordHasher.hash(password), phone);
        if (roles == null || roles.isEmpty()) {
            user.addRole(Role.VISITOR);
        } else {
            user.setRoles(new HashSet<>(roles));
        }
        userRepository.save(user);
        auditLogService.log(HistoryAction.USER_REGISTERED, user,
                "User registered: " + user.getEmail(), "User", user.getId());
        return toResponse(user);
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found: " + id));
    }

    private AdminDtos.UserResponse toResponse(User user) {
        return new AdminDtos.UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhone(),
                user.isActive(),
                user.getRoles(),
                user.isCoach());
    }

    private AdminDtos.CoachProfileResponse toCoachResponse(CoachProfile profile) {
        List<AdminDtos.SportResponse> specialties = profile.getSpecialties().stream()
                .map(AdminDtos.SportResponse::from)
                .toList();
        return new AdminDtos.CoachProfileResponse(
                profile.getId(),
                profile.getUser().getId(),
                profile.getUser().getFullName(),
                profile.getBio(),
                profile.getCertification(),
                specialties);
    }
}
