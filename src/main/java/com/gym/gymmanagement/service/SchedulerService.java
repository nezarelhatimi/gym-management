package com.gym.gymmanagement.service;

import com.gym.gymmanagement.model.Subscription;
import com.gym.gymmanagement.model.SubscriptionStatus;
import com.gym.gymmanagement.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SchedulerService {

    private final SubscriptionRepository subscriptionRepository;

    @Scheduled(cron = "0 0 0 * * *")
    public void expireSubscriptions() {
        List<Subscription> active = subscriptionRepository
            .findByUserIdAndStatus(null, SubscriptionStatus.ACTIVE)
            .stream().toList();

        for (Subscription sub : active) {
            if (sub.getEndDate().isBefore(LocalDate.now())) {
                sub.setStatus(SubscriptionStatus.EXPIRED);
                subscriptionRepository.save(sub);
            }
        }
    }
}