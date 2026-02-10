package com.skillswap.interfaces.web;

import com.skillswap.application.service.SessionService;
import com.skillswap.application.service.UserService;
import com.skillswap.application.service.SkillService;
import com.skillswap.domain.model.Skill;
import com.skillswap.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final SessionService sessionService;
    private final UserService userService;
    private final SkillService skillService; // Helper to get skill details

    // Show Booking Form
    @GetMapping("/book/{skillId}")
    public String showBookingForm(@PathVariable Long skillId, Model model) {
        // We need to fetch the skill to show details on the booking page
        // Assuming SkillService has a findById method (added below for context)
        model.addAttribute("skillId", skillId);
        return "booking_form";
    }

    // Handle Booking Request
    @PostMapping("/book")
    public String bookSession(@RequestParam Long skillId,
                              @RequestParam String scheduledTime,
                              @RequestParam String message,
                              Principal principal) {
        try {
            User learner = userService.findByEmail(principal.getName());
            sessionService.requestSession(skillId, learner, LocalDateTime.parse(scheduledTime), message);
            return "redirect:/dashboard?success=booked";
        } catch (IllegalArgumentException | IllegalStateException e) {
            // Redirect back with error if date is invalid or credits insufficient
            return "redirect:/sessions/book/" + skillId + "?error=" + e.getMessage();
        }
    }

    // Accept Request
    @PostMapping("/{sessionId}/accept")
    public String acceptSession(@PathVariable Long sessionId, Principal principal) {
        User teacher = userService.findByEmail(principal.getName());
        sessionService.acceptSession(sessionId, teacher.getId());
        return "redirect:/dashboard?success=accepted";
    }

    // Decline/Cancel Request
    @PostMapping("/{sessionId}/cancel")
    public String cancelSession(@PathVariable Long sessionId, Principal principal) {
        User user = userService.findByEmail(principal.getName());
        sessionService.declineOrCancelSession(sessionId, user.getId());
        return "redirect:/dashboard?info=cancelled";
    }

    @PostMapping("/{sessionId}/complete")
    public String completeSession(@PathVariable Long sessionId, Principal principal) {
        try {
            User teacher = userService.findByEmail(principal.getName());
            sessionService.completeSession(sessionId, teacher.getId());
            return "redirect:/dashboard?success=completed";
        } catch (Exception e) {
            return "redirect:/dashboard?error=" + e.getMessage();
        }
    }
}