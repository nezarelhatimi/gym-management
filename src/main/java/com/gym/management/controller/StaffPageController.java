package com.gym.management.controller;

import com.gym.management.service.UserService;
import com.gym.management.service.WorkAttendanceService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/staff")
public class StaffPageController {

    private final WorkAttendanceService workAttendanceService;
    private final UserService userService;

    public StaffPageController(WorkAttendanceService workAttendanceService,
                               UserService userService) {
        this.workAttendanceService = workAttendanceService;
        this.userService = userService;
    }

    @GetMapping
    public String page(
            @RequestParam(required = false) Long coachId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            Model model) {
        model.addAttribute("coaches", userService.listCoaches());
        model.addAttribute("records", workAttendanceService.list(coachId, from, to));
        model.addAttribute("openShifts", workAttendanceService.openShifts());
        model.addAttribute("report", workAttendanceService.report(from, to));
        model.addAttribute("coachId", coachId);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "staff/index";
    }

    @PostMapping("/work/check-in")
    public String checkIn(@RequestParam Long coachId, RedirectAttributes redirect) {
        try {
            workAttendanceService.checkIn(coachId);
            redirect.addFlashAttribute("message", "Check-in enregistré");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/staff";
    }

    @PostMapping("/work/{id}/check-out")
    public String checkOut(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            workAttendanceService.checkOut(id);
            redirect.addFlashAttribute("message", "Shift clôturé");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/staff";
    }
}
