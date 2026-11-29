
package com.gym.management.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gym.management.model.enums.BookingStatus;
import com.gym.management.model.enums.SessionStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sessions")
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    private String title;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sport_id", nullable = false)
    private Sport sport;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coach_id")
    private CoachProfile coach;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SessionStatus status = SessionStatus.SCHEDULED;

    @Column(nullable = false)
    private int capacity;

    @JsonIgnore
    @OneToMany(mappedBy = "session", fetch = FetchType.LAZY)
    private List<Booking> bookings = new ArrayList<>();

    public Session() {
    }

    public Session(Sport sport, Room room, CoachProfile coach,
                   LocalDateTime startTime, LocalDateTime endTime,
                   int capacity) {
        this.sport = sport;
        this.room = room;
        this.coach = coach;
        this.startTime = startTime;
        this.endTime = endTime;
        this.capacity = capacity;
    }

    public int getConfirmedCount() {
        if (bookings == null) {
            return 0;
        }

        return (int) bookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED)
                .count();
    }

    public int getAvailablePlaces() {
        return Math.max(0, capacity - getConfirmedCount());
    }

    public boolean isFull() {
        return getAvailablePlaces() <= 0;
    }

    public boolean isBookable() {
        return status == SessionStatus.SCHEDULED
                && startTime != null
                && startTime.isAfter(LocalDateTime.now())
                && !isFull();
    }

    public boolean overlapsWith(Session other) {
        if (other == null || startTime == null || endTime == null
                || other.startTime == null || other.endTime == null) {
            return false;
        }

        return startTime.isBefore(other.endTime)
                && other.startTime.isBefore(endTime);
    }

    public void cancel() {
        this.status = SessionStatus.CANCELLED;
    }

    public void complete() {
        this.status = SessionStatus.COMPLETED;
    }

    // Getters and setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Sport getSport() {
        return sport;
    }

    public void setSport(Sport sport) {
        this.sport = sport;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public CoachProfile getCoach() {
        return coach;
    }

    public void setCoach(CoachProfile coach) {
        this.coach = coach;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public SessionStatus getStatus() {
        return status;
    }

    public void setStatus(SessionStatus status) {
        this.status = status;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    // Compatibility with the class diagram naming

    public int getMaxParticipants() {
        return capacity;
    }

    public void setMaxParticipants(int maxParticipants) {
        this.capacity = maxParticipants;
    }

    public List<Booking> getBookings() {
        return bookings;
    }

    public void setBookings(List<Booking> bookings) {
        this.bookings = bookings;
    }
}
