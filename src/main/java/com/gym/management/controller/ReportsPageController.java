package com.gym.management.controller;

import com.gym.management.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/reports")
public class ReportsPageController {

    private final ReportService reportService;

    public ReportsPageController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    public String reports(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            Model model) {
        model.addAttribute("paymentReport", reportService.paymentReport(from, to));
        model.addAttribute("subscriptionReport", reportService.subscriptionReport());
        model.addAttribute("staffReport", reportService.staffHoursReport(from, to));
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "reports/index";
    }
}
