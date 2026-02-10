package com.skillswap.application.service;

import com.skillswap.domain.model.Conversation;
import com.skillswap.domain.model.Message;
import com.skillswap.domain.model.User;
import com.skillswap.domain.repository.ConversationRepository;
import com.skillswap.domain.repository.MessageRepository;
import com.skillswap.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    public List<Conversation> getUserConversations(User user) {
        return conversationRepository.findAllByUser(user);
    }

    public Conversation getOrCreateConversation(User u1, User u2) {
        if (u1.getId().equals(u2.getId())) {
            throw new IllegalArgumentException("Cannot chat with yourself.");
        }

        User user1 = u1.getId() < u2.getId() ? u1 : u2;
        User user2 = u1.getId() < u2.getId() ? u2 : u1;

        return conversationRepository.findByUser1AndUser2(user1, user2)
            .orElseGet(() -> {
                Conversation c = new Conversation();
                c.setUser1(user1);
                c.setUser2(user2);
                return conversationRepository.save(c);
            });
    }

    public Conversation getConversationById(Long id) {
        return conversationRepository.findById(id).orElseThrow();
    }

    @Transactional
    public void sendMessage(Long conversationId, User sender, String content) {
        Conversation conversation = conversationRepository.findById(conversationId)
            .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));

        if (!conversation.getUser1().equals(sender) && !conversation.getUser2().equals(sender)) {
            throw new SecurityException("You are not part of this conversation.");
        }

        Message message = new Message();
        message.setConversation(conversation);
        message.setSender(sender);
        message.setContent(content);
        messageRepository.save(message);

        conversation.setLastUpdated(LocalDateTime.now());
        conversationRepository.save(conversation);
    }
}