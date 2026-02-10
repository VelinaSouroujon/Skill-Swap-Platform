package com.skillswap.interfaces.web;

import com.skillswap.application.service.SessionService;
import com.skillswap.application.service.UserService;
import com.skillswap.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final UserService userService;
    private final SessionService sessionService;

    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal) {
        User user = userService.findByEmail(principal.getName());

        model.addAttribute("user", user);
        model.addAttribute("learningSessions", sessionService.getSessionsForLearner(user));
        model.addAttribute("teachingSessions", sessionService.getSessionsForTeacher(user));

        return "dashboard";
    }
}