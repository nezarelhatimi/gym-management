package com.gym.management.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gym.management.model.enums.SubscriptionStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "subscriptions")
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private SubscriptionPlan plan;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubscriptionStatus status = SubscriptionStatus.PENDING;

    @JsonIgnore
    @OneToMany(mappedBy = "subscription", fetch = FetchType.LAZY)
    private List<Payment> payments = new ArrayList<>();

    public Subscription() {
    }

    public Subscription(User user, SubscriptionPlan plan, LocalDate startDate) {
        this.user = user;
        this.plan = plan;
        this.startDate = startDate;
        this.endDate = startDate.plusMonths(plan.getDurationMonths());
    }

    public boolean isActive() {
        return status == SubscriptionStatus.ACTIVE
                && endDate != null
                && !endDate.isBefore(LocalDate.now());
    }

    public void activate() {
        this.status = SubscriptionStatus.ACTIVE;
    }

    public void cancel() {
        this.status = SubscriptionStatus.CANCELLED;
    }

    public void renew() {
        LocalDate newStart = (endDate != null && endDate.isAfter(LocalDate.now()))
                ? endDate
                : LocalDate.now();
        this.startDate = newStart;
        this.endDate = newStart.plusMonths(plan.getDurationMonths());
        this.status = SubscriptionStatus.ACTIVE;
    }

    public BigDecimal getTotalPaid() {
        return payments.stream()
                .filter(p -> p.getStatus() == com.gym.management.model.enums.PaymentStatus.PAID)
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean covers(Sport sport) {
        return plan.includesSport(sport);
    }

    public boolean canBook(Session session) {
        return isActive()
                && session != null
                && session.getSport() != null
                && covers(session.getSport())
                && session.isBookable();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public SubscriptionPlan getPlan() {
        return plan;
    }

    public void setPlan(SubscriptionPlan plan) {
        this.plan = plan;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public void setStatus(SubscriptionStatus status) {
        this.status = status;
    }

    public List<Payment> getPayments() {
        return payments;
    }

    public void setPayments(List<Payment> payments) {
        this.payments = payments;
    }
}
