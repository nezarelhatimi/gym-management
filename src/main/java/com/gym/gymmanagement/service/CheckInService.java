package com.gym.gymmanagement.service;

import com.gym.gymmanagement.model.CheckIn;
import com.gym.gymmanagement.model.User;
import com.gym.gymmanagement.repository.CheckInRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CheckInService {

    private final CheckInRepository checkInRepository;

    public CheckIn checkIn(User user) {
        CheckIn checkIn = CheckIn.builder()
            .user(user)
            .entryTime(LocalDateTime.now())
            .build();
        return checkInRepository.save(checkIn);
    }

    public CheckIn checkOut(Long checkInId) {
        CheckIn checkIn = checkInRepository.findById(checkInId)
            .orElseThrow(() -> new RuntimeException("CheckIn not found"));
        checkIn.setExitTime(LocalDateTime.now());
        return checkInRepository.save(checkIn);
    }

    public List<CheckIn> findByUser(Long userId) {
        return checkInRepository.findByUserId(userId);
    }
}