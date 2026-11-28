package com.gym.gymmanagement.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CoachProfile {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    private String bio;
    private String speciality;

    @OneToMany(mappedBy = "coachProfile", cascade = CascadeType.ALL)
    private List<CoachAvailability> availabilities;
}