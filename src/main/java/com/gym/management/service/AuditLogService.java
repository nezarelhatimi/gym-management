package com.gym.management.service;

import com.gym.management.dto.AuditDtos;
import com.gym.management.model.AuditLog;
import com.gym.management.model.User;
import com.gym.management.model.enums.HistoryAction;
import com.gym.management.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void log(HistoryAction action, User user, String description, String entityType, Long entityId) {
        AuditLog log = new AuditLog(user, action, description, entityType, entityId);
        auditLogRepository.save(log);
    }

    @Transactional(readOnly = true)
    public List<AuditDtos.AuditLogResponse> find(Long userId, HistoryAction action,
                                                 LocalDateTime from, LocalDateTime to) {
        List<AuditLog> logs;
        if (userId != null) {
            logs = auditLogRepository.findByUserIdOrderByCreatedAtDesc(userId);
        } else if (action != null) {
            logs = auditLogRepository.findByActionOrderByCreatedAtDesc(action);
        } else if (from != null && to != null) {
            logs = auditLogRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(from, to);
        } else {
            logs = auditLogRepository.findTop200ByOrderByCreatedAtDesc();
        }
        return logs.stream().map(AuditDtos.AuditLogResponse::from).toList();
    }
}
