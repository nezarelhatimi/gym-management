package com.gym.gymmanagement.service;

import com.gym.gymmanagement.model.HistoryEvent;
import com.gym.gymmanagement.model.User;
import com.gym.gymmanagement.repository.HistoryEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HistoryService {

    private final HistoryEventRepository historyEventRepository;

    public void log(String eventType, String description, User actor) {
        HistoryEvent event = HistoryEvent.builder()
            .eventType(eventType)
            .description(description)
            .actor(actor)
            .build();
        historyEventRepository.save(event);
    }

    public List<HistoryEvent> findAll() {
        return historyEventRepository.findAllByOrderByOccurredAtDesc();
    }
}