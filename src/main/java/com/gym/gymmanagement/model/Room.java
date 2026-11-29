
package com.gym.gymmanagement.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String name;

    private String type;

    private int capacity;

    private boolean active;

    // Kept for compatibility with the existing project
    private String description;

    // Check whether the room can accommodate the requested participants
    public boolean hasCapacityFor(int participants) {
        return participants > 0 && participants <= capacity;
    }
}
