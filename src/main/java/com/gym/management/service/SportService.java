package com.gym.management.service;

import com.gym.management.dto.AdminDtos;
import com.gym.management.exception.BusinessException;
import com.gym.management.exception.NotFoundException;
import com.gym.management.model.Sport;
import com.gym.management.model.enums.HistoryAction;
import com.gym.management.repository.SportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SportService {

    private final SportRepository sportRepository;
    private final AuditLogService auditLogService;

    public SportService(SportRepository sportRepository, AuditLogService auditLogService) {
        this.sportRepository = sportRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public List<AdminDtos.SportResponse> list() {
        return sportRepository.findAll().stream().map(AdminDtos.SportResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public AdminDtos.SportResponse get(Long id) {
        return AdminDtos.SportResponse.from(findSport(id));
    }

    @Transactional
    public AdminDtos.SportResponse create(AdminDtos.SportRequest request) {
        if (sportRepository.existsByNameIgnoreCase(request.name())) {
            throw new BusinessException("Sport already exists: " + request.name());
        }
        Sport sport = new Sport(request.name(), request.description());
        if (request.active() != null) {
            sport.setActive(request.active());
        }
        sportRepository.save(sport);
        auditLogService.log(HistoryAction.ADMIN_ACTION, null,
                "Sport created: " + sport.getName(), "Sport", sport.getId());
        return AdminDtos.SportResponse.from(sport);
    }

    @Transactional
    public AdminDtos.SportResponse update(Long id, AdminDtos.SportRequest request) {
        Sport sport = findSport(id);
        sport.setName(request.name());
        sport.setDescription(request.description());
        if (request.active() != null) {
            sport.setActive(request.active());
        }
        sportRepository.save(sport);
        auditLogService.log(HistoryAction.ADMIN_ACTION, null,
                "Sport updated: " + sport.getName(), "Sport", sport.getId());
        return AdminDtos.SportResponse.from(sport);
    }

    @Transactional
    public void deactivate(Long id) {
        Sport sport = findSport(id);
        sport.setActive(false);
        sportRepository.save(sport);
        auditLogService.log(HistoryAction.ADMIN_ACTION, null,
                "Sport deactivated: " + sport.getName(), "Sport", sport.getId());
    }

    private Sport findSport(Long id) {
        return sportRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Sport not found: " + id));
    }
}
