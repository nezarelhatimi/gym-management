package com.gym.management.service;

import com.gym.management.dto.AdminDtos;
import com.gym.management.exception.NotFoundException;
import com.gym.management.model.Room;
import com.gym.management.model.enums.HistoryAction;
import com.gym.management.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final AuditLogService auditLogService;

    public RoomService(RoomRepository roomRepository, AuditLogService auditLogService) {
        this.roomRepository = roomRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public List<AdminDtos.RoomResponse> list() {
        return roomRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AdminDtos.RoomResponse get(Long id) {
        return toResponse(findRoom(id));
    }

    @Transactional
    public AdminDtos.RoomResponse create(AdminDtos.RoomRequest request) {
        Room room = new Room(request.name(), request.type(), request.capacity());
        if (request.active() != null) {
            room.setActive(request.active());
        }
        roomRepository.save(room);
        auditLogService.log(HistoryAction.ADMIN_ACTION, null,
                "Room created: " + room.getName(), "Room", room.getId());
        return toResponse(room);
    }

    @Transactional
    public AdminDtos.RoomResponse update(Long id, AdminDtos.RoomRequest request) {
        Room room = findRoom(id);
        room.setName(request.name());
        room.setType(request.type());
        room.setCapacity(request.capacity());
        if (request.active() != null) {
            room.setActive(request.active());
        }
        roomRepository.save(room);
        auditLogService.log(HistoryAction.ADMIN_ACTION, null,
                "Room updated: " + room.getName(), "Room", room.getId());
        return toResponse(room);
    }

    @Transactional
    public void deactivate(Long id) {
        Room room = findRoom(id);
        room.setActive(false);
        roomRepository.save(room);
        auditLogService.log(HistoryAction.ADMIN_ACTION, null,
                "Room deactivated: " + room.getName(), "Room", room.getId());
    }

    private Room findRoom(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Room not found: " + id));
    }

    private AdminDtos.RoomResponse toResponse(Room room) {
        return new AdminDtos.RoomResponse(
                room.getId(), room.getName(), room.getType(), room.getCapacity(), room.isActive());
    }
}
