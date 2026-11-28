package com.gym.gymmanagement.repository;

import com.gym.gymmanagement.model.Sport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SportRepository extends JpaRepository<Sport, Long> {
}