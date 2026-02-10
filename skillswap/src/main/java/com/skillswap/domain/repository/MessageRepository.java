package com.skillswap.domain.repository;

import com.skillswap.domain.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByConversationOrderByCreatedAtAsc(com.skillswap.domain.model.Conversation conversation);
}