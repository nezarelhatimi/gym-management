package com.gym.management.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "coach_profiles")
public class CoachProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    private String bio;

    private String certification;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "coach_specialties",
            joinColumns = @JoinColumn(name = "coach_id"),
            inverseJoinColumns = @JoinColumn(name = "sport_id")
    )
    private Set<Sport> specialties = new HashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "coach", fetch = FetchType.LAZY)
    private List<CoachAvailability> availabilities = new ArrayList<>();

    public CoachProfile() {
    }

    public CoachProfile(User user, String bio, String certification) {
        this.user = user;
        this.bio = bio;
        this.certification = certification;
    }

    public boolean canTeach(Sport sport) {
        if (sport == null || sport.getId() == null) {
            return false;
        }
        return specialties.stream().anyMatch(s -> sport.getId().equals(s.getId()));
    }

    public boolean isAvailableBetween(LocalDateTime start, LocalDateTime end) {
        return availabilities.stream().anyMatch(a -> a.covers(start, end));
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

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getCertification() {
        return certification;
    }

    public void setCertification(String certification) {
        this.certification = certification;
    }

    public Set<Sport> getSpecialties() {
        return specialties;
    }

    public void setSpecialties(Set<Sport> specialties) {
        this.specialties = specialties;
    }

    public List<CoachAvailability> getAvailabilities() {
        return availabilities;
    }

    public void setAvailabilities(List<CoachAvailability> availabilities) {
        this.availabilities = availabilities;
    }
}
