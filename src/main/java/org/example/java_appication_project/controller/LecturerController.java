package org.example.java_appication_project.controller;

import jakarta.servlet.http.HttpSession;
import org.example.java_appication_project.dto.EvaluationRequest;
import org.example.java_appication_project.service.AuthService;
import org.example.java_appication_project.service.LecturerService;
import org.example.java_appication_project.model.Status;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/lecturer")
public class LecturerController {
    private final LecturerService lecturerService;
    private final AuthService authService;

    public LecturerController(LecturerService lecturerService, AuthService authService) {
        this.lecturerService = lecturerService;
        this.authService = authService;
    }

    @GetMapping("/dashboard")
    public String dashboard(
            HttpSession session,
            @RequestParam(defaultValue = "overview") String tab,
            Model model
    ) {
        Long userId = (Long) session.getAttribute("userId");
        var lecturer = lecturerService.findLecturerByUserId(userId);
        model.addAttribute("profile", authService.getUserById(userId));
        model.addAttribute("lecturer", lecturer);
        model.addAttribute("activeTab", tab);
        var pendingSessions = lecturerService.getPendingSessions(lecturer.getId());
        var equipments = lecturerService.getEquipments();
        var allSessions = lecturerService.getAllSessionsForLecturer(lecturer.getId());
        model.addAttribute("pendingSessions", pendingSessions != null ? pendingSessions : new ArrayList<>());
        model.addAttribute("allSessions", allSessions != null ? allSessions : new ArrayList<>());
        model.addAttribute("equipments", equipments != null ? equipments : new ArrayList<>());
        model.addAttribute("evaluationRequest", new EvaluationRequest("", Collections.emptyList()));
        model.addAttribute("pendingCount", pendingSessions != null ? pendingSessions.size() : 0);
        model.addAttribute("completedCount", lecturerService.countSessionsByStatus(lecturer.getId(), Status.COMPLETED));
        return "lecturer/dashboard";
    }

    @PostMapping("/sessions/{id}/complete")
    public String complete(
            @PathVariable Long id,
            @RequestParam String evaluation,
            @RequestParam(required = false) List<Long> equipmentIds,
            @RequestParam(required = false) List<Integer> quantities,
            HttpSession session,
            Model model
    ) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            var lecturer = lecturerService.findLecturerByUserId(userId);
            List<Long> eIds = equipmentIds != null ? equipmentIds : List.of();
            List<Integer> qtys = quantities != null ? quantities : List.of();
            int n = Math.min(eIds.size(), qtys.size());
            List<org.example.java_appication_project.dto.BorrowItemRequest> items = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                Long eid = eIds.get(i);
                Integer q = qtys.get(i);
                if (eid != null && eid > 0 && q != null && q > 0) {
                    items.add(new org.example.java_appication_project.dto.BorrowItemRequest(eid, q));
                }
            }
            if (items.isEmpty()) {
                throw new IllegalArgumentException("Vui long chon it nhat mot thiet bi va so luong hop le");
            }
            EvaluationRequest request = new EvaluationRequest(evaluation, items);
            lecturerService.completeSession(lecturer.getId(), id, request);
            return "redirect:/lecturer/dashboard?tab=sessions";
        } catch (Exception ex) {
            model.addAttribute("error", ex.getMessage());
            return dashboard(session, "sessions", model);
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
            return "redirect:/lecturer/dashboard?tab=profile";
        } catch (Exception ex) {
            model.addAttribute("error", ex.getMessage());
            return dashboard(session, "profile", model);
        }
    }
}
