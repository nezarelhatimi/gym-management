package com.gym.gymmanagement.service;

import com.gym.gymmanagement.model.Sport;
import com.gym.gymmanagement.repository.SportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SportService {

    private final SportRepository sportRepository;

    public List<Sport> findAll() { return sportRepository.findAll(); }

    public Sport findById(Long id) {
        return sportRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Sport not found"));
    }

    public Sport save(Sport sport) { return sportRepository.save(sport); }

    public void delete(Long id) { sportRepository.deleteById(id); }
}