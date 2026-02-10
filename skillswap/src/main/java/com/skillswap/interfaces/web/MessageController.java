package com.skillswap.interfaces.web;

import com.skillswap.application.service.MessageService;
import com.skillswap.application.service.UserService;
import com.skillswap.domain.model.Conversation;
import com.skillswap.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequestMapping("/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;
    private final UserService userService;

    // Inbox: List all conversations
    @GetMapping
    public String inbox(Model model, Principal principal) {
        User currentUser = userService.findByEmail(principal.getName());
        model.addAttribute("conversations", messageService.getUserConversations(currentUser));
        model.addAttribute("currentUser", currentUser);
        return "inbox";
    }

    @GetMapping("/chat/{otherUserId}")
    public String openChat(@PathVariable Long otherUserId, Model model, Principal principal) {
        User currentUser = userService.findByEmail(principal.getName());
        User otherUser = userService.findById(otherUserId);

        Conversation conversation = messageService.getOrCreateConversation(currentUser, otherUser);

        model.addAttribute("conversation", conversation);
        model.addAttribute("messages", conversation.getMessages());
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("otherUser", otherUser);

        return "chat_detail";
    }

    @PostMapping("/send")
    public String sendMessage(@RequestParam Long conversationId,
                              @RequestParam String content,
                              Principal principal) {
        User currentUser = userService.findByEmail(principal.getName());
        messageService.sendMessage(conversationId, currentUser, content);

        Conversation c = messageService.getConversationById(conversationId);
        Long otherUserId = c.getUser1().equals(currentUser) ? c.getUser2().getId() : c.getUser1().getId();

        return "redirect:/messages/chat/" + otherUserId;
    }
}