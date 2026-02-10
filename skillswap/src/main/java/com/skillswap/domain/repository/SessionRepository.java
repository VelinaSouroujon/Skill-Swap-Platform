package com.skillswap.domain.repository;

import com.skillswap.domain.model.Session;
import com.skillswap.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SessionRepository extends JpaRepository<Session, Long> {
    // For "Manage Upcoming Sessions" and "Manage Session Requests"
    List<Session> findByLearnerOrderByScheduledTimeDesc(User learner);

    List<Session> findByTeacherOrderByScheduledTimeDesc(User teacher);
}