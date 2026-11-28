package com.gym.management.dto;

import com.gym.management.model.AuditLog;
import com.gym.management.model.enums.HistoryAction;

import java.time.LocalDateTime;

public final class AuditDtos {

    private AuditDtos() {
    }

    public record AuditLogResponse(
            Long id,
            Long userId,
            String user,
            HistoryAction action,
            String description,
            String entityType,
            Long entityId,
            LocalDateTime createdAt) {
        public static AuditLogResponse from(AuditLog log) {
            return new AuditLogResponse(
                    log.getId(),
                    log.getUser() != null ? log.getUser().getId() : null,
                    log.getUser() != null ? log.getUser().getFullName() : "system",
                    log.getAction(),
                    log.getDescription(),
                    log.getEntityType(),
                    log.getEntityId(),
                    log.getCreatedAt());
        }
    }
}
