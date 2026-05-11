package org.example.java_appication_project.controller;

import org.example.java_appication_project.model.Equipment;
import org.example.java_appication_project.service.AuthService;
import org.example.java_appication_project.service.AdminService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final AdminService adminService;
    private final AuthService authService;

    public AdminController(AdminService adminService, AuthService authService) {
        this.adminService = adminService;
        this.authService = authService;
    }

    @GetMapping("/dashboard")
    public String dashboard(
            @SessionAttribute("userId") Long userId,
            @RequestParam(defaultValue = "overview") String tab,
            Model model
    ) {
        var equipments = adminService.getEquipments();
        var pendingRecords = adminService.getPendingIssuingRecords();
        model.addAttribute("profile", authService.getUserById(userId));
        model.addAttribute("activeTab", tab);
        model.addAttribute("equipments", equipments != null ? equipments : new ArrayList<>());
        model.addAttribute("pendingRecords", pendingRecords != null ? pendingRecords : new ArrayList<>());
        model.addAttribute("recordItemSummary", adminService.getPendingRecordItemSummary());
        return "admin/dashboard";
    }

    @PostMapping("/equipments")
    public String createEquipment(@RequestParam String name, @RequestParam String description, @RequestParam int quantity) {
        Equipment equipment = new Equipment();
        equipment.setName(name);
        equipment.setDescription(description);
        equipment.setQuantity(quantity);
        adminService.saveEquipment(equipment);
        return "redirect:/admin/dashboard?tab=equipment-create";
    }

    @PostMapping("/equipments/{id}/delete")
    public String deleteEquipment(@PathVariable Long id) {
        adminService.deleteEquipment(id);
        return "redirect:/admin/dashboard?tab=equipment-list";
    }

    @PostMapping("/equipments/{id}/update")
    public String updateEquipment(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam int quantity
    ) {
        adminService.updateEquipment(id, name, description, quantity);
        return "redirect:/admin/dashboard?tab=equipment-list";
    }

    @PostMapping("/records/{id}/issue")
    public String issue(@PathVariable Long id, @SessionAttribute("userId") Long userId, Model model) {
        try {
            adminService.issueRecord(id);
            return "redirect:/admin/dashboard?tab=issuing";
        } catch (Exception ex) {
            model.addAttribute("error", ex.getMessage());
            return dashboard(userId, "issuing", model);
        }
    }

    @PostMapping("/profile")
    public String updateProfile(
            @SessionAttribute("userId") Long userId,
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam(required = false) String phone
    ) {
        authService.updateProfile(userId, fullName, email, phone);
        return "redirect:/admin/dashboard?tab=profile";
    }
}
