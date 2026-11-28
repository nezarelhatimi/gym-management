package com.gym.management.service;

import com.gym.management.dto.ReceptionDtos;
import com.gym.management.exception.BusinessException;
import com.gym.management.exception.NotFoundException;
import com.gym.management.model.Payment;
import com.gym.management.model.Subscription;
import com.gym.management.model.SubscriptionPlan;
import com.gym.management.model.User;
import com.gym.management.model.enums.HistoryAction;
import com.gym.management.model.enums.PaymentMethodType;
import com.gym.management.model.enums.Role;
import com.gym.management.model.enums.SubscriptionStatus;
import com.gym.management.repository.PaymentRepository;
import com.gym.management.repository.SubscriptionPlanRepository;
import com.gym.management.repository.SubscriptionRepository;
import com.gym.management.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionPlanRepository planRepository;
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;
    private final AuditLogService auditLogService;

    public SubscriptionService(SubscriptionRepository subscriptionRepository,
                               SubscriptionPlanRepository planRepository,
                               UserRepository userRepository,
                               PaymentRepository paymentRepository,
                               AuditLogService auditLogService) {
        this.subscriptionRepository = subscriptionRepository;
        this.planRepository = planRepository;
        this.userRepository = userRepository;
        this.paymentRepository = paymentRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public ReceptionDtos.SubscriptionResponse create(ReceptionDtos.CreateSubscriptionRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new NotFoundException("User not found: " + request.userId()));
        SubscriptionPlan plan = planRepository.findById(request.planId())
                .orElseThrow(() -> new NotFoundException("Subscription plan not found: " + request.planId()));
        if (!plan.isActive()) {
            throw new BusinessException("Subscription plan is not active: " + plan.getName());
        }

        Subscription subscription = new Subscription(user, plan, LocalDate.now());
        subscription.activate();
        subscriptionRepository.save(subscription);

        Payment payment = new Payment(subscription, plan.getPrice(), request.method(), request.reference());
        payment.markPaid();
        paymentRepository.save(payment);
        subscription.getPayments().add(payment);

        if (!user.hasRole(Role.MEMBER)) {
            user.addRole(Role.MEMBER);
            userRepository.save(user);
        }

        auditLogService.log(HistoryAction.SUBSCRIPTION_CREATED, user,
                "Subscription created for " + user.getFullName() + " on plan " + plan.getName(),
                "Subscription", subscription.getId());
        auditLogService.log(HistoryAction.PAYMENT_SUCCESS, user,
                "Payment of " + plan.getPrice() + " received for subscription " + subscription.getId(),
                "Payment", payment.getId());

        return toResponse(subscription);
    }

    @Transactional
    public ReceptionDtos.SubscriptionResponse renew(Long id, PaymentMethodType method, String reference) {
        Subscription subscription = findSubscription(id);
        subscription.renew();
        subscriptionRepository.save(subscription);

        Payment payment = new Payment(subscription, subscription.getPlan().getPrice(),
                method != null ? method : PaymentMethodType.CASH, reference);
        payment.markPaid();
        paymentRepository.save(payment);
        subscription.getPayments().add(payment);

        auditLogService.log(HistoryAction.SUBSCRIPTION_RENEWED, subscription.getUser(),
                "Subscription renewed until " + subscription.getEndDate(), "Subscription", subscription.getId());
        auditLogService.log(HistoryAction.PAYMENT_SUCCESS, subscription.getUser(),
                "Renewal payment of " + subscription.getPlan().getPrice(),
                "Payment", payment.getId());

        return toResponse(subscription);
    }

    @Transactional
    public ReceptionDtos.SubscriptionResponse cancel(Long id) {
        Subscription subscription = findSubscription(id);
        if (subscription.getStatus() == SubscriptionStatus.CANCELLED) {
            throw new BusinessException("Subscription is already cancelled");
        }
        subscription.cancel();
        subscriptionRepository.save(subscription);
        auditLogService.log(HistoryAction.SUBSCRIPTION_CANCELLED, subscription.getUser(),
                "Subscription cancelled: " + subscription.getId(), "Subscription", subscription.getId());
        return toResponse(subscription);
    }

    @Transactional(readOnly = true)
    public List<ReceptionDtos.SubscriptionResponse> listByUser(Long userId) {
        return subscriptionRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ReceptionDtos.SubscriptionResponse get(Long id) {
        return toResponse(findSubscription(id));
    }

    @Transactional(readOnly = true)
    public ReceptionDtos.SubscriptionResponse activeForUser(Long userId) {
        Subscription subscription = subscriptionRepository
                .findFirstByUserIdAndStatusOrderByEndDateDesc(userId, SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new NotFoundException("No active subscription for user: " + userId));
        return toResponse(subscription);
    }

    private Subscription findSubscription(Long id) {
        return subscriptionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Subscription not found: " + id));
    }

    private ReceptionDtos.SubscriptionResponse toResponse(Subscription subscription) {
        return new ReceptionDtos.SubscriptionResponse(
                subscription.getId(),
                subscription.getUser().getId(),
                subscription.getUser().getFullName(),
                subscription.getPlan().getId(),
                subscription.getPlan().getName(),
                subscription.getStartDate(),
                subscription.getEndDate(),
                subscription.getStatus(),
                subscription.getTotalPaid());
    }
}
