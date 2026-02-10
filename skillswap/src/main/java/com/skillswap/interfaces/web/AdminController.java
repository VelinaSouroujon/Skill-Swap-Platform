package com.skillswap.interfaces.web;

import com.skillswap.application.service.ReportService;
import com.skillswap.application.service.SkillService;
import com.skillswap.application.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final SkillService skillService;
    private final ReportService reportService;

    @GetMapping
    public String adminDashboard() {
        return "redirect:/admin/users";
    }

    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.findAllUsers());
        return "admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String toggleRole(@PathVariable Long id) {
        userService.toggleUserRole(id);
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/credits")
    public String adjustCredits(@PathVariable Long id, @RequestParam Integer amount) {
        userService.adjustCredits(id, amount);
        return "redirect:/admin/users";
    }

    @GetMapping("/skills")
    public String listSkills(Model model) {
        model.addAttribute("skills", skillService.getAllSkills());
        return "admin/skills";
    }

    @PostMapping("/skills/{id}/delete")
    public String deleteSkill(@PathVariable Long id) {
        skillService.deleteSkill(id);
        return "redirect:/admin/skills";
    }

    @GetMapping("/reports")
    public String listReports(Model model) {
        model.addAttribute("reports", reportService.getOpenReports());
        return "admin/reports";
    }

    @PostMapping("/reports/{id}/resolve")
    public String resolveReport(@PathVariable Long id) {
        reportService.resolveReport(id);
        return "redirect:/admin/reports";
    }
}