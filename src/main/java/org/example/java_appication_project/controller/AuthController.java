package org.example.java_appication_project.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.example.java_appication_project.dto.LoginRequest;
import org.example.java_appication_project.dto.RegisterRequest;
import org.example.java_appication_project.model.User;
import org.example.java_appication_project.service.AuthService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping({"/admin/login", "/lecturer/login", "/student/login"})
    public String roleLoginAlias() {
        return "redirect:/auth/login";
    }

    @GetMapping("/auth/register")
    public String registerPage(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest("", "", "", "", ""));
        return "auth/register";
    }

    @PostMapping("/auth/register")
    public String register(
            @Valid @ModelAttribute RegisterRequest registerRequest,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "Vui long dien day du thong tin");
            return "auth/register";
        }
        try {
            authService.registerStudent(registerRequest);
            return "redirect:/auth/login";
        } catch (Exception ex) {
            model.addAttribute("error", ex.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/auth/login")
    public String loginPage(Model model) {
        model.addAttribute("loginRequest", new LoginRequest("", ""));
        return "auth/login";
    }

    @PostMapping("/auth/login")
    public String login(
            @Valid @ModelAttribute LoginRequest loginRequest,
            BindingResult bindingResult,
            HttpSession session,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "Thong tin dang nhap khong hop le");
            return "auth/login";
        }
        try {
            User user = authService.login(loginRequest);
            session.setAttribute("userId", user.getId());
            session.setAttribute("role", user.getRole());
            session.setAttribute("fullName", user.getFullName());

            return switch (user.getRole()) {
                case STUDENT -> "redirect:/student/dashboard";
                case LECTURER -> "redirect:/lecturer/dashboard";
                case ADMIN -> "redirect:/admin/dashboard";
            };
        } catch (Exception ex) {
            model.addAttribute("error", ex.getMessage());
            return "auth/login";
        }
    }

    @PostMapping("/auth/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/auth/login";
    }
}
