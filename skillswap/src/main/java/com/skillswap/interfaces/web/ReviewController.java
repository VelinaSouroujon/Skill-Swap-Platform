package com.skillswap.interfaces.web;

import com.skillswap.application.service.ReviewService;
import com.skillswap.application.service.UserService;
import com.skillswap.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final UserService userService;

    @GetMapping("/create/{sessionId}")
    public String showReviewForm(@PathVariable Long sessionId, Model model) {
        model.addAttribute("sessionId", sessionId);
        return "review_form";
    }

    @PostMapping("/create")
    public String submitReview(@RequestParam Long sessionId,
                               @RequestParam Integer rating,
                               @RequestParam String comment,
                               Principal principal) {

        User user = userService.findByEmail(principal.getName());
        reviewService.addReview(sessionId, rating, comment, user.getId());

        return "redirect:/dashboard?success=reviewed";
    }
}