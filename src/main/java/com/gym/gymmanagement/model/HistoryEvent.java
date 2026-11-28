package com.gym.gymmanagement.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class HistoryEvent {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String eventType;
    private String description;

    @ManyToOne
    private User actor;

    private LocalDateTime occurredAt;

    @PrePersist
    public void prePersist() {
        this.occurredAt = LocalDateTime.now();
    }
}