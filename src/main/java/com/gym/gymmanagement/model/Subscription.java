package com.gym.gymmanagement.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Subscription {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private User user;

    @ManyToOne(optional = false)
    private SubscriptionPlan plan;

    private LocalDate startDate;
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    private SubscriptionStatus status;

    @OneToMany(mappedBy = "subscription")
    private List<Payment> payments;

    public boolean isActive() {
        return status == SubscriptionStatus.ACTIVE
            && !LocalDate.now().isAfter(endDate);
    }

    public boolean covers(Session session) {
        return isActive()
            && !session.getStartTime().toLocalDate().isBefore(startDate)
            && !session.getStartTime().toLocalDate().isAfter(endDate)
            && plan.getSports().contains(session.getSport());
    }

    public boolean canBook(Session session) {
        return this.user.equals(session.getCoachProfile() != null ? session.getCoachProfile().getUser() : null)
            || covers(session);
    }
}