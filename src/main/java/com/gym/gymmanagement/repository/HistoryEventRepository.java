package com.gym.gymmanagement.repository;

import com.gym.gymmanagement.model.HistoryEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HistoryEventRepository extends JpaRepository<HistoryEvent, Long> {
    List<HistoryEvent> findAllByOrderByOccurredAtDesc();
}