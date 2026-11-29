
package com.gym.gymmanagement.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    private String title;

    @ManyToOne(optional = false)
    private Sport sport;

    @ManyToOne(optional = false)
    private Room room;

    @ManyToOne
    private CoachProfile coachProfile;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private int maxCapacity;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private SessionStatus status = SessionStatus.SCHEDULED;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Booking> bookings = new ArrayList<>();

    // Number of confirmed bookings
    public int getConfirmedCount() {
        if (bookings == null) {
            return 0;
        }

        return (int) bookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED)
                .count();
    }

    // Number of available places
    public int getAvailablePlaces() {
        return Math.max(0, maxCapacity - getConfirmedCount());
    }

    // Check whether the session is full
    public boolean isFull() {
        return getConfirmedCount() >= maxCapacity;
    }

    // Check whether the session accepts bookings
    public boolean isBookable() {
        return status == SessionStatus.SCHEDULED && !isFull();
    }

    // Check whether two sessions overlap
    public boolean overlapsWith(Session other) {
        if (other == null ||
                startTime == null ||
                endTime == null ||
                other.startTime == null ||
                other.endTime == null) {
            return false;
        }

        return startTime.isBefore(other.endTime)
                && other.startTime.isBefore(endTime);
    }

    // Cancel the session
    public void cancel() {
        this.status = SessionStatus.CANCELLED;
    }

    // Mark the session as completed
    public void complete() {
        this.status = SessionStatus.COMPLETED;
    }

    // Compatibility with the previous implementation
    public int availableSpots() {
        return getAvailablePlaces();
    }
}
