package com.skillswap.application.service;

import com.skillswap.domain.model.Review;
import com.skillswap.domain.model.Session;
import com.skillswap.domain.model.SessionStatus;
import com.skillswap.domain.model.User;
import com.skillswap.domain.repository.ReviewRepository;
import com.skillswap.domain.repository.SessionRepository;
import com.skillswap.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;

    @Transactional
    public void addReview(Long sessionId, Integer rating, String comment, Long reviewerId) {
        Session session = sessionRepository.findById(sessionId)
            .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        if (!session.getLearner().getId().equals(reviewerId)) {
            throw new SecurityException("Only the learner can review this session.");
        }

        if (session.getStatus() != SessionStatus.COMPLETED) {
            throw new IllegalStateException("You cannot leave a review until the teacher marks the session as completed.");
        }

        User teacher = session.getTeacher();

        Review review = new Review();
        review.setRating(rating);
        review.setComment(comment);
        review.setSession(session);
        review.setReviewer(session.getLearner());
        review.setTarget(teacher);

        reviewRepository.save(review);

        updateUserReputation(teacher, rating);
    }

    private void updateUserReputation(User teacher, Integer newRating) {
        int currentCount = teacher.getReviewCount();
        double currentAvg = teacher.getAverageRating();

        double newAvg = ((currentAvg * currentCount) + newRating) / (currentCount + 1);

        teacher.setReviewCount(currentCount + 1);
        teacher.setAverageRating(newAvg);

        userRepository.save(teacher);
    }
}