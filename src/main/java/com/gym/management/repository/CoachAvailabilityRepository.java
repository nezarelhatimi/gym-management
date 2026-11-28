package com.gym.management.repository;

import com.gym.management.model.CoachAvailability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CoachAvailabilityRepository extends JpaRepository<CoachAvailability, Long> {

    List<CoachAvailability> findByCoachId(Long coachId);
}
