package com.skillswap.interfaces.web;

import com.skillswap.application.service.SkillService;
import com.skillswap.application.service.UserService;
import com.skillswap.domain.model.Skill;
import com.skillswap.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class SkillController {

    private final SkillService skillService;
    private final UserService userService;

//    @GetMapping("/")
//    public String home(Model model) {
//        model.addAttribute("skills", skillService.getAllSkills());
//        return "index";
//    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) String category,
                       @RequestParam(required = false) String sort,
                       Model model,
                       Principal principal) {

        User currentUser = null;
        if (principal != null) {
            currentUser = userService.findByEmail(principal.getName());
        }

        model.addAttribute("skills", skillService.searchSkills(category, sort, currentUser));
        model.addAttribute("categories", skillService.getAllCategories());

        model.addAttribute("selectedCategory", category);
        model.addAttribute("selectedSort", sort);

        return "index";
    }

    @GetMapping("/skills/manage")
    public String mySkills(Model model, Principal principal) {
        User user = userService.findByEmail(principal.getName());
        model.addAttribute("skills", skillService.getSkillsByTeacher(user));
        return "my_skills";
    }

    @GetMapping("/skills/new")
    public String showCreateSkillForm(Model model) {
        model.addAttribute("skill", new Skill());
        return "skill_form";
    }

    @PostMapping("/skills/new")
    public String createSkill(@ModelAttribute Skill skill, Principal principal) {
        User teacher = userService.findByEmail(principal.getName());
        skillService.createSkill(skill, teacher);
        return "redirect:/skills/manage";
    }
}