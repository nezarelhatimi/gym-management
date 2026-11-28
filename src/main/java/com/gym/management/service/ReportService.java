package com.gym.management.service;

import com.gym.management.dto.ReportDtos;
import com.gym.management.model.Payment;
import com.gym.management.model.Subscription;
import com.gym.management.model.enums.PaymentMethodType;
import com.gym.management.model.enums.PaymentStatus;
import com.gym.management.model.enums.SubscriptionStatus;
import com.gym.management.repository.PaymentRepository;
import com.gym.management.repository.SubscriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    private final PaymentRepository paymentRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final WorkAttendanceService workAttendanceService;

    public ReportService(PaymentRepository paymentRepository,
                         SubscriptionRepository subscriptionRepository,
                         WorkAttendanceService workAttendanceService) {
        this.paymentRepository = paymentRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.workAttendanceService = workAttendanceService;
    }

    @Transactional(readOnly = true)
    public ReportDtos.PaymentReport paymentReport(LocalDateTime from, LocalDateTime to) {
        LocalDateTime start = from != null ? from : LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime end = to != null ? to : LocalDateTime.now();

        List<Payment> payments = paymentRepository
                .findByPaymentDateBetweenOrderByPaymentDateDesc(start, end);
        BigDecimal totalPaid = paymentRepository
                .sumAmountByStatusBetween(PaymentStatus.PAID, start, end);
        if (totalPaid == null) {
            totalPaid = BigDecimal.ZERO;
        }

        long paidCount = payments.stream()
                .filter(p -> p.getStatus() == PaymentStatus.PAID)
                .count();

        Map<String, BigDecimal> byMethod = new LinkedHashMap<>();
        for (Object[] row : paymentRepository.sumAmountGroupedByMethod(PaymentStatus.PAID, start, end)) {
            byMethod.put(((PaymentMethodType) row[0]).name(), toBigDecimal(row[1]));
        }

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (Object[] row : paymentRepository.countGroupedByStatus(start, end)) {
            byStatus.put(((PaymentStatus) row[0]).name(), ((Number) row[1]).longValue());
        }

        List<ReportDtos.PaymentRow> rows = payments.stream()
                .map(payment -> new ReportDtos.PaymentRow(
                        payment.getId(),
                        payment.getSubscription().getUser().getFullName(),
                        payment.getSubscription().getPlan().getName(),
                        payment.getAmount(),
                        payment.getMethod(),
                        payment.getStatus(),
                        payment.getPaymentDate(),
                        payment.getReference()))
                .toList();

        return new ReportDtos.PaymentReport(start, end, totalPaid, paidCount, byMethod, byStatus, rows);
    }

    @Transactional(readOnly = true)
    public ReportDtos.SubscriptionReport subscriptionReport() {
        long total = subscriptionRepository.count();
        long active = subscriptionRepository.countByStatus(SubscriptionStatus.ACTIVE);
        long pending = subscriptionRepository.countByStatus(SubscriptionStatus.PENDING);
        long expired = subscriptionRepository.countByStatus(SubscriptionStatus.EXPIRED);
        long cancelled = subscriptionRepository.countByStatus(SubscriptionStatus.CANCELLED);

        BigDecimal revenue = paymentRepository.sumAmountByStatusBetween(
                PaymentStatus.PAID, LocalDateTime.of(2000, 1, 1, 0, 0), LocalDateTime.now());
        if (revenue == null) {
            revenue = BigDecimal.ZERO;
        }

        List<ReportDtos.SubscriptionRow> recent = subscriptionRepository
                .findTop20ByOrderByCreatedAtDesc()
                .stream()
                .map(this::toSubscriptionRow)
                .toList();

        return new ReportDtos.SubscriptionReport(total, active, pending, expired, cancelled, revenue, recent);
    }

    public ReportDtos.StaffHoursReport staffHoursReport(LocalDateTime from, LocalDateTime to) {
        return workAttendanceService.report(from, to);
    }

    private ReportDtos.SubscriptionRow toSubscriptionRow(Subscription subscription) {
        return new ReportDtos.SubscriptionRow(
                subscription.getId(),
                subscription.getUser().getFullName(),
                subscription.getPlan().getName(),
                subscription.getStartDate(),
                subscription.getEndDate(),
                subscription.getStatus(),
                subscription.getTotalPaid());
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        return new BigDecimal(value.toString());
    }
}
