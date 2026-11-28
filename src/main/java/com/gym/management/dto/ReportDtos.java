package com.gym.management.dto;

import com.gym.management.model.enums.PaymentMethodType;
import com.gym.management.model.enums.PaymentStatus;
import com.gym.management.model.enums.SubscriptionStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public final class ReportDtos {

    private ReportDtos() {
    }

    public record PaymentRow(
            Long id,
            String member,
            String plan,
            BigDecimal amount,
            PaymentMethodType method,
            PaymentStatus status,
            LocalDateTime paymentDate,
            String reference) {
    }

    public record PaymentReport(
            LocalDateTime from,
            LocalDateTime to,
            BigDecimal totalPaid,
            long paidCount,
            Map<String, BigDecimal> byMethod,
            Map<String, Long> byStatus,
            List<PaymentRow> payments) {
    }

    public record SubscriptionRow(
            Long id,
            String member,
            String plan,
            LocalDate startDate,
            LocalDate endDate,
            SubscriptionStatus status,
            BigDecimal totalPaid) {
    }

    public record SubscriptionReport(
            long total,
            long active,
            long pending,
            long expired,
            long cancelled,
            BigDecimal revenue,
            List<SubscriptionRow> recent) {
    }

    public record StaffHoursRow(
            Long coachId,
            String coachName,
            double totalHours,
            long shifts) {
    }

    public record StaffHoursReport(
            LocalDateTime from,
            LocalDateTime to,
            double totalHours,
            long totalShifts,
            List<StaffHoursRow> rows) {
    }
}
