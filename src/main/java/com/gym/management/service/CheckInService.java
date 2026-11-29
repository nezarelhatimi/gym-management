package com.gym.management.service;

import com.gym.management.dto.ReceptionDtos;
import com.gym.management.exception.BusinessException;
import com.gym.management.exception.NotFoundException;
import com.gym.management.model.CheckIn;
import com.gym.management.model.User;
import com.gym.management.model.enums.AccessType;
import com.gym.management.model.enums.HistoryAction;
import com.gym.management.model.enums.SubscriptionStatus;
import com.gym.management.repository.CheckInRepository;
import com.gym.management.repository.SubscriptionRepository;
import com.gym.management.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CheckInService {

    private final CheckInRepository checkInRepository;
    private final UserRepository userRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final AuditLogService auditLogService;

    public CheckInService(CheckInRepository checkInRepository,
                          UserRepository userRepository,
                          SubscriptionRepository subscriptionRepository,
                          AuditLogService auditLogService) {
        this.checkInRepository = checkInRepository;
        this.userRepository = userRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public ReceptionDtos.CheckInResponse checkInMember(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));
        if (!user.isActive()) {
            throw new BusinessException("User account is disabled");
        }
        if (checkInRepository.findFirstByUserIdAndCheckOutTimeIsNullOrderByCheckInTimeDesc(userId).isPresent()) {
            throw new BusinessException("Member is already checked in");
        }
        boolean hasActiveSubscription = subscriptionRepository
                .findFirstByUserIdAndStatusOrderByEndDateDesc(userId, SubscriptionStatus.ACTIVE)
                .isPresent();
        if (!hasActiveSubscription) {
            auditLogService.log(HistoryAction.ACCESS_DENIED, user,
                    "Access denied for " + user.getFullName() + ": no active subscription",
                    "CheckIn", null);
            throw new BusinessException("Access denied: member has no active subscription");
        }

        CheckIn checkIn = new CheckIn(user, AccessType.FREE_TRAINING);
        checkInRepository.save(checkIn);
        auditLogService.log(HistoryAction.CHECK_IN, user,
                "Member check-in: " + user.getFullName(), "CheckIn", checkIn.getId());
        return toResponse(checkIn);
    }

    @Transactional
    public ReceptionDtos.CheckInResponse checkOutMember(Long userId) {
        CheckIn checkIn = checkInRepository
                .findFirstByUserIdAndCheckOutTimeIsNullOrderByCheckInTimeDesc(userId)
                .orElseThrow(() -> new BusinessException("Member is not checked in"));
        checkIn.close();
        checkInRepository.save(checkIn);
        auditLogService.log(HistoryAction.CHECK_OUT, checkIn.getUser(),
                "Member check-out: " + checkIn.getUser().getFullName(), "CheckIn", checkIn.getId());
        return toResponse(checkIn);
    }

    @Transactional(readOnly = true)
    public List<ReceptionDtos.CheckInResponse> listByUser(Long userId) {
        return checkInRepository.findByUserIdOrderByCheckInTimeDesc(userId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ReceptionDtos.CheckInResponse> listBetween(
            LocalDateTime from, LocalDateTime to) {

        if (from == null || to == null || from.isAfter(to)) {
            throw new BusinessException("Invalid date range");
        }

        return checkInRepository
                .findByCheckInTimeBetweenOrderByCheckInTimeDesc(from, to)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReceptionDtos.CheckInResponse> openCheckIns() {
        return checkInRepository.findByCheckOutTimeIsNullOrderByCheckInTimeDesc()
                .stream().map(this::toResponse).toList();
    }

    private ReceptionDtos.CheckInResponse toResponse(CheckIn checkIn) {
        return new ReceptionDtos.CheckInResponse(
                checkIn.getId(),
                checkIn.getUser().getId(),
                checkIn.getUser().getFullName(),
                checkIn.getCheckInTime(),
                checkIn.getCheckOutTime(),
                checkIn.getType(),
                checkIn.isInside(),
                checkIn.getDurationMinutes());
    }
}
