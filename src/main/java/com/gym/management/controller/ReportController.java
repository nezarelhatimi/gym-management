package com.gym.management.controller;

import com.gym.management.dto.ReportDtos;
import com.gym.management.service.ReportService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/reports")
@Tag(name = "Rapports", description = "Rapports des paiements, abonnements et heures du personnel")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/payments")
    public ReportDtos.PaymentReport payments(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return reportService.paymentReport(from, to);
    }

    @GetMapping("/subscriptions")
    public ReportDtos.SubscriptionReport subscriptions() {
        return reportService.subscriptionReport();
    }

    @GetMapping("/staff-hours")
    public ReportDtos.StaffHoursReport staffHours(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return reportService.staffHoursReport(from, to);
    }
}
