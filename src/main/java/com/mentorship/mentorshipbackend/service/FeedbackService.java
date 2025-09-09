package com.mentorship.mentorshipbackend.service;

import com.mentorship.mentorshipbackend.entity.Feedback;

import java.util.List;

public interface FeedbackService {
    Feedback createFeedback(Feedback feedback);
    Feedback getFeedbackById(Long id);
    List<Feedback> getAllFeedbacks();
    Feedback updateFeedback(Long id, Feedback feedback);
    void deleteFeedback(Long id);
}