package org.example.java_appication_project.controller;

import jakarta.servlet.http.HttpSession;
import org.example.java_appication_project.dto.BookingRequest;
import org.example.java_appication_project.service.AuthService;
import org.example.java_appication_project.service.StudentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.example.java_appication_project.model.MentoringSession;
import org.example.java_appication_project.model.Status;

@Controller
@RequestMapping("/student")
public class StudentController {
    private final StudentService studentService;
    private final AuthService authService;

    public StudentController(StudentService studentService, AuthService authService) {
        this.studentService = studentService;
        this.authService = authService;
    }

    @GetMapping("/dashboard")
    public String dashboard(
            HttpSession httpSession,
            @RequestParam(defaultValue = "overview") String tab,
            Model model
    ) {
        Long userId = (Long) httpSession.getAttribute("userId");
        var sessions = studentService.getMySessions(userId);
        model.addAttribute("sessions", sessions);
        model.addAttribute("lecturers", studentService.getAllLecturers());
        var departments = studentService.getAllDepartments();
        Long defaultDepartmentId = departments.isEmpty() ? null : departments.get(0).getId();
        model.addAttribute("departments", departments);
        model.addAttribute("evaluationBySessionId", studentService.getEvaluationBySessionId(userId));
        model.addAttribute("borrowingDetailsBySessionId", studentService.getBorrowingDetailsBySessionId(userId));
        model.addAttribute("profile", authService.getUserById(userId));
        model.addAttribute("activeTab", tab);
        model.addAttribute("bookingRequest", new BookingRequest(defaultDepartmentId, null, LocalDate.now().plusDays(1), LocalTime.of(8, 0)));
        model.addAllAttributes(computeStudentDashboardStats(userId, sessions));
        model.addAttribute("upcomingSessions", sessions.stream()
                .filter(s -> s.getStatus() == Status.PENDING)
                .filter(s -> LocalDateTime.of(s.getSessionDate(), s.getSessionTime()).isAfter(LocalDateTime.now()))
                .limit(5)
                .collect(Collectors.toList()));
        return "student/dashboard";
    }

    private Map<String, Object> computeStudentDashboardStats(Long userId, java.util.List<MentoringSession> sessions) {
        Map<String, Object> m = new HashMap<>();
        int total = sessions.size();
        int upcoming = 0;
        int completed = 0;
        for (MentoringSession s : sessions) {
            if (s.getStatus() == Status.COMPLETED) {
                completed++;
            }
            if (s.getStatus() == Status.PENDING) {
                LocalDateTime when = LocalDateTime.of(s.getSessionDate(), s.getSessionTime());
                if (!when.isBefore(LocalDateTime.now())) {
                    upcoming++;
                }
            }
        }
        var bySession = studentService.getBorrowingDetailsBySessionId(userId);
        long borrowedKinds = bySession.values().stream()
                .flatMap(java.util.Collection::stream)
                .map(d -> d.getEquipment().getId())
                .distinct()
                .count();
        m.put("statTotalBookings", total);
        m.put("statUpcoming", upcoming);
        m.put("statCompleted", completed);
        m.put("statBorrowedKinds", (int) borrowedKinds);
        return m;
    }

    @PostMapping("/book")
    public String book(@ModelAttribute BookingRequest bookingRequest, HttpSession session, Model model) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            studentService.bookSession(userId, bookingRequest);
            return "redirect:/student/dashboard?tab=history";
        } catch (Exception ex) {
            model.addAttribute("error", ex.getMessage());
            return dashboard(session, "booking", model);
        }
    }

    @PostMapping("/sessions/{id}/cancel")
    public String cancel(@PathVariable Long id, HttpSession session, Model model) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            studentService.cancelSession(userId, id);
            return "redirect:/student/dashboard?tab=sessions";
        } catch (Exception ex) {
            model.addAttribute("error", ex.getMessage());
            return dashboard(session, "history", model);
        }
    }

    @PostMapping("/profile")
    public String updateProfile(
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam(required = false) String phone,
            HttpSession session,
            Model model
    ) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            authService.updateProfile(userId, fullName, email, phone);
            return "redirect:/student/dashboard?tab=profile";
        } catch (Exception ex) {
            model.addAttribute("error", ex.getMessage());
            return dashboard(session, "profile", model);
        }
    }
}
