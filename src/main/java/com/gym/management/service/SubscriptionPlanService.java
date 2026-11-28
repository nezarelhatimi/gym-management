package com.gym.management.service;

import com.gym.management.dto.AdminDtos;
import com.gym.management.exception.BusinessException;
import com.gym.management.exception.NotFoundException;
import com.gym.management.model.Sport;
import com.gym.management.model.SubscriptionPlan;
import com.gym.management.model.enums.HistoryAction;
import com.gym.management.repository.SportRepository;
import com.gym.management.repository.SubscriptionPlanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class SubscriptionPlanService {

    private final SubscriptionPlanRepository planRepository;
    private final SportRepository sportRepository;
    private final AuditLogService auditLogService;

    public SubscriptionPlanService(SubscriptionPlanRepository planRepository,
                                   SportRepository sportRepository,
                                   AuditLogService auditLogService) {
        this.planRepository = planRepository;
        this.sportRepository = sportRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public List<AdminDtos.PlanResponse> list() {
        return planRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AdminDtos.PlanResponse get(Long id) {
        return toResponse(findPlan(id));
    }

    @Transactional
    public AdminDtos.PlanResponse create(AdminDtos.PlanRequest request) {
        if (planRepository.existsByNameIgnoreCase(request.name())) {
            throw new BusinessException("Plan already exists: " + request.name());
        }
        SubscriptionPlan plan = new SubscriptionPlan(
                request.name(), request.description(), request.price(), request.durationMonths());
        if (request.active() != null) {
            plan.setActive(request.active());
        }
        plan.setIncludedSports(resolveSports(request.sportIds()));
        planRepository.save(plan);
        auditLogService.log(HistoryAction.ADMIN_ACTION, null,
                "Subscription plan created: " + plan.getName(), "SubscriptionPlan", plan.getId());
        return toResponse(plan);
    }

    @Transactional
    public AdminDtos.PlanResponse update(Long id, AdminDtos.PlanRequest request) {
        SubscriptionPlan plan = findPlan(id);
        plan.setName(request.name());
        plan.setDescription(request.description());
        plan.setPrice(request.price());
        plan.setDurationMonths(request.durationMonths());
        if (request.active() != null) {
            plan.setActive(request.active());
        }
        if (request.sportIds() != null) {
            plan.setIncludedSports(resolveSports(request.sportIds()));
        }
        planRepository.save(plan);
        auditLogService.log(HistoryAction.ADMIN_ACTION, null,
                "Subscription plan updated: " + plan.getName(), "SubscriptionPlan", plan.getId());
        return toResponse(plan);
    }

    @Transactional
    public void deactivate(Long id) {
        SubscriptionPlan plan = findPlan(id);
        plan.setActive(false);
        planRepository.save(plan);
        auditLogService.log(HistoryAction.ADMIN_ACTION, null,
                "Subscription plan deactivated: " + plan.getName(), "SubscriptionPlan", plan.getId());
    }

    private Set<Sport> resolveSports(Set<Long> sportIds) {
        Set<Sport> sports = new HashSet<>();
        if (sportIds == null) {
            return sports;
        }
        for (Long sportId : sportIds) {
            sports.add(sportRepository.findById(sportId)
                    .orElseThrow(() -> new NotFoundException("Sport not found: " + sportId)));
        }
        return sports;
    }

    private SubscriptionPlan findPlan(Long id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Subscription plan not found: " + id));
    }

    private AdminDtos.PlanResponse toResponse(SubscriptionPlan plan) {
        List<AdminDtos.SportResponse> sports = plan.getIncludedSports().stream()
                .map(AdminDtos.SportResponse::from)
                .toList();
        return new AdminDtos.PlanResponse(
                plan.getId(),
                plan.getName(),
                plan.getDescription(),
                plan.getPrice(),
                plan.getDurationMonths(),
                plan.isActive(),
                sports);
    }
}
