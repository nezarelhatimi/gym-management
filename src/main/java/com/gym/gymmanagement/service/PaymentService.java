package com.gym.gymmanagement.service;

import com.gym.gymmanagement.model.*;
import com.gym.gymmanagement.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public List<Payment> findBySubscription(Long subId) {
        return paymentRepository.findBySubscriptionId(subId);
    }

    public Payment recordPayment(Subscription subscription, PaymentMethod method) {
        Payment payment = Payment.builder()
            .subscription(subscription)
            .amount(subscription.getPlan().getPrice())
            .method(method)
            .status(PaymentStatus.COMPLETED)
            .paidAt(LocalDateTime.now())
            .build();
        return paymentRepository.save(payment);
    }
}