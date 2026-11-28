package com.gym.gymmanagement.repository;

import com.gym.gymmanagement.model.CoachProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CoachProfileRepository extends JpaRepository<CoachProfile, Long> {
    Optional<CoachProfile> findByUserId(Long userId);
}