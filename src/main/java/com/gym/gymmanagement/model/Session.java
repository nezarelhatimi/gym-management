package com.gym.gymmanagement.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Session {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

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
    private SessionStatus status;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL)
    private List<Booking> bookings;

    public int availableSpots() {
        long confirmed = bookings == null ? 0 :
            bookings.stream().filter(b -> b.getStatus() == BookingStatus.CONFIRMED).count();
        return maxCapacity - (int) confirmed;
    }
}