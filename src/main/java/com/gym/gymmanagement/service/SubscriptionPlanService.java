package com.gym.gymmanagement.service;

import com.gym.gymmanagement.model.SubscriptionPlan;
import com.gym.gymmanagement.repository.SubscriptionPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubscriptionPlanService {

    private final SubscriptionPlanRepository planRepository;

    public List<SubscriptionPlan> findAll() { return planRepository.findAll(); }

    public List<SubscriptionPlan> findActive() { return planRepository.findByActiveTrue(); }

    public SubscriptionPlan findById(Long id) {
        return planRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Plan not found"));
    }

    public SubscriptionPlan save(SubscriptionPlan plan) { return planRepository.save(plan); }

    public void delete(Long id) { planRepository.deleteById(id); }
}