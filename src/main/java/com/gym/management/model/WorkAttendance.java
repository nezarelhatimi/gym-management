package com.gym.management.model;

import jakarta.persistence.*;

import java.time.Duration;
import java.time.LocalDateTime;

@Entity
@Table(name = "work_attendances")
public class WorkAttendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "coach_id", nullable = false)
    private CoachProfile coach;

    @Column(nullable = false)
    private LocalDateTime checkInTime = LocalDateTime.now();

    private LocalDateTime checkOutTime;

    public WorkAttendance() {
    }

    public WorkAttendance(CoachProfile coach, LocalDateTime checkInTime) {
        this.coach = coach;
        this.checkInTime = checkInTime;
    }

    public void checkOut() {
        if (checkOutTime == null) {
            checkOutTime = LocalDateTime.now();
        }
    }

    public double getHours() {
        LocalDateTime end = checkOutTime != null ? checkOutTime : LocalDateTime.now();
        long minutes = Duration.between(checkInTime, end).toMinutes();
        return minutes / 60.0;
    }

    public boolean isOpen() {
        return checkOutTime == null;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CoachProfile getCoach() {
        return coach;
    }

    public void setCoach(CoachProfile coach) {
        this.coach = coach;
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
}
