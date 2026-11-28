package com.gym.gymmanagement.service;

import com.gym.gymmanagement.model.Room;
import com.gym.gymmanagement.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;

    public List<Room> findAll() { return roomRepository.findAll(); }

    public Room findById(Long id) {
        return roomRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Room not found"));
    }

    public Room save(Room room) { return roomRepository.save(room); }

    public void delete(Long id) { roomRepository.deleteById(id); }
}