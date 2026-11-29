
package com.gym.gymmanagement.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private User user;

    @ManyToOne(optional = false)
    private Session session;

    @ManyToOne
    private Subscription subscription;

    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    private LocalDateTime bookedAt;

    // Compatibility with the class diagram
    public LocalDateTime getBookingDate() {
        return bookedAt;
    }

    public void setBookingDate(LocalDateTime bookingDate) {
        this.bookedAt = bookingDate;
    }

    // Automatically set the booking date before insertion
    @PrePersist
    public void prePersist() {
        if (this.bookedAt == null) {
            this.bookedAt = LocalDateTime.now();
        }
    }

    // Confirm the booking
    public void confirm() {
        this.status = BookingStatus.CONFIRMED;
    }

    // Cancel the booking
    public void cancel() {
        this.status = BookingStatus.CANCELLED;
    }

    // Check whether the booking is confirmed
    public boolean isConfirmed() {
        return this.status == BookingStatus.CONFIRMED;
    }

    // Check whether the subscription covers this booking
    public boolean isCoveredBySubscription() {

        if (subscription == null || user == null || session == null) {
            return false;
        }

        if (subscription.getUser() == null) {
            return false;
        }

        boolean sameUser =
                subscription.getUser() == user ||
                        (subscription.getUser().getId() != null
                                && subscription.getUser().getId().equals(user.getId()));

        return sameUser && subscription.covers(session);
    }
}
