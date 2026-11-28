package com.gym.management.model;

import com.gym.management.model.enums.AccessType;
import jakarta.persistence.*;

import java.time.Duration;
import java.time.LocalDateTime;

@Entity
@Table(name = "check_ins")
public class CheckIn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private LocalDateTime checkInTime = LocalDateTime.now();

    private LocalDateTime checkOutTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccessType type = AccessType.FREE_TRAINING;

    public CheckIn() {
    }

    public CheckIn(User user, AccessType type) {
        this.user = user;
        this.type = type;
    }

    public boolean isInside() {
        return checkOutTime == null;
    }

    public void close() {
        if (checkOutTime == null) {
            checkOutTime = LocalDateTime.now();
        }
    }

    public long getDurationMinutes() {
        LocalDateTime end = checkOutTime != null ? checkOutTime : LocalDateTime.now();
        return Duration.between(checkInTime, end).toMinutes();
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

    public LocalDateTime getCheckInTime() {
        return checkInTime;
    }

    public void setCheckInTime(LocalDateTime checkInTime) {
        this.checkInTime = checkInTime;
    }

    public LocalDateTime getCheckOutTime() {
        return checkOutTime;
    }

    public void setCheckOutTime(LocalDateTime checkOutTime) {
        this.checkOutTime = checkOutTime;
    }

    public AccessType getType() {
        return type;
    }

    public void setType(AccessType type) {
        this.type = type;
    }
}
