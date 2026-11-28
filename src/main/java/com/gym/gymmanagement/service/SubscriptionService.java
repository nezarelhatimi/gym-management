package com.gym.gymmanagement.service;

import com.gym.gymmanagement.model.*;
import com.gym.gymmanagement.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;

    public List<Subscription> findByUser(Long userId) {
        return subscriptionRepository.findByUserId(userId);
    }

    public Subscription findById(Long id) {
        return subscriptionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Subscription not found"));
    }

    public Subscription create(User user, SubscriptionPlan plan) {
        Subscription sub = Subscription.builder()
            .user(user)
            .plan(plan)
            .startDate(LocalDate.now())
            .endDate(LocalDate.now().plusDays(plan.getDurationDays()))
            .status(SubscriptionStatus.ACTIVE)
            .build();
        return subscriptionRepository.save(sub);
    }

    public Subscription save(Subscription subscription) {
        return subscriptionRepository.save(subscription);
    }

    public void expire(Long id) {
        Subscription sub = findById(id);
        sub.setStatus(SubscriptionStatus.EXPIRED);
        subscriptionRepository.save(sub);
    }

    public void cancel(Long id) {
        Subscription sub = findById(id);
        sub.setStatus(SubscriptionStatus.CANCELLED);
        subscriptionRepository.save(sub);
    }
}