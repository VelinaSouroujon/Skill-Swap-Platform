package com.skillswap.application.service;

import com.skillswap.domain.model.Session;
import com.skillswap.domain.model.SessionStatus;
import com.skillswap.domain.model.Skill;
import com.skillswap.domain.model.User;
import com.skillswap.domain.repository.SessionRepository;
import com.skillswap.domain.repository.UserRepository;
import com.skillswap.domain.repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SessionService {

    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;

    /**
     * Use Case: Book a Session
     * Logic: Checks credit balance, holds credits, creates request.
     */
    @Transactional
    public void requestSession(Long skillId, User learner, LocalDateTime scheduledTime, String message) {
        if (scheduledTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Cannot book a session in the past.");
        }

        Skill skill = skillRepository.findById(skillId)
            .orElseThrow(() -> new IllegalArgumentException("Skill not found"));

        if (skill.getTeacher().getId().equals(learner.getId())) {
            throw new IllegalStateException("You cannot book your own skill.");
        }

        if (learner.getCredits() < skill.getCreditsRequired()) {
            throw new IllegalStateException("Insufficient credits.");
        }

        learner.setCredits(learner.getCredits() - skill.getCreditsRequired());
        userRepository.save(learner);

        Session session = new Session();
        session.setSkill(skill);
        session.setLearner(learner);
        session.setTeacher(skill.getTeacher());
        session.setScheduledTime(scheduledTime);
        session.setDurationMinutes(skill.getDurationMinutes());
        session.setCreditCost(skill.getCreditsRequired());
        session.setStatus(SessionStatus.PENDING);
        session.setMessage(message);

        sessionRepository.save(session);
    }

    @Transactional
    public void completeSession(Long sessionId, Long teacherId) {
        Session session = sessionRepository.findById(sessionId)
            .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        if (!session.getTeacher().getId().equals(teacherId)) {
            throw new SecurityException("Only the teacher can mark this session as completed.");
        }

        if (session.getStatus() != SessionStatus.CONFIRMED) {
            throw new IllegalStateException("Session must be confirmed before completion.");
        }

        if (LocalDateTime.now().isBefore(session.getScheduledTime())) {
            throw new IllegalStateException("Cannot mark session as completed before it starts.");
        }

        session.setStatus(SessionStatus.COMPLETED);
        sessionRepository.save(session);
    }

    @Transactional
    public void acceptSession(Long sessionId, Long teacherId) {
        Session session = sessionRepository.findById(sessionId)
            .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        if (!session.getTeacher().getId().equals(teacherId)) {
            throw new SecurityException("Not authorized to accept this session.");
        }

        session.setStatus(SessionStatus.CONFIRMED);

        // Transfer credits to teacher
        User teacher = session.getTeacher();
        teacher.setCredits(teacher.getCredits() + session.getCreditCost());

        userRepository.save(teacher);
        sessionRepository.save(session);
    }

    /**
     * Use Case: Manage Session Requests (Decline/Cancel)
     * Logic: Refund credits to learner.
     */
    @Transactional
    public void declineOrCancelSession(Long sessionId, Long userId) {
        Session session = sessionRepository.findById(sessionId)
            .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        // Allow Learner to cancel or Teacher to decline
        boolean isTeacher = session.getTeacher().getId().equals(userId);
        boolean isLearner = session.getLearner().getId().equals(userId);

        if (!isTeacher && !isLearner) {
            throw new SecurityException("Not authorized.");
        }

        // Refund Learner
        if (session.getStatus() == SessionStatus.PENDING || session.getStatus() == SessionStatus.CONFIRMED) {
            User learner = session.getLearner();
            learner.setCredits(learner.getCredits() + session.getCreditCost());
            userRepository.save(learner);

            // If Confirmed and cancelled by teacher, we might deduce from teacher,
            // but for MVP we just reverse the "Earned" credit if it was already added.
            if (session.getStatus() == SessionStatus.CONFIRMED && isTeacher) {
                User teacher = session.getTeacher();
                teacher.setCredits(teacher.getCredits() - session.getCreditCost());
                userRepository.save(teacher);
            }
        }

        session.setStatus(isTeacher ? SessionStatus.REJECTED : SessionStatus.CANCELLED);
        sessionRepository.save(session);
    }

    public List<Session> getSessionsForLearner(User learner) {
        return sessionRepository.findByLearnerOrderByScheduledTimeDesc(learner);
    }

    public List<Session> getSessionsForTeacher(User teacher) {
        return sessionRepository.findByTeacherOrderByScheduledTimeDesc(teacher);
    }
}