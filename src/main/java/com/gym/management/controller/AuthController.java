package com.gym.management.controller;

import com.gym.management.dto.ReceptionDtos;
import com.gym.management.dto.RegisterForm;
import com.gym.management.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new RegisterForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute("user") RegisterForm form) {
        if (userService.existsByEmail(form.getEmail())) {
            return "redirect:/register?error";
        }
        userService.registerVisitor(new ReceptionDtos.RegisterVisitorRequest(
                form.getFirstName(),
                form.getLastName(),
                form.getEmail(),
                form.getPassword(),
                form.getPhone()));
        return "redirect:/login?registered";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }
}
