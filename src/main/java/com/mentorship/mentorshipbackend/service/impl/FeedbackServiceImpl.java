package com.mentorship.mentorshipbackend.service.impl;

import com.mentorship.mentorshipbackend.entity.Feedback;
import com.mentorship.mentorshipbackend.repository.FeedbackRepository;
import com.mentorship.mentorshipbackend.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackRepository feedbackRepository;

    @Override
    public Feedback createFeedback(Feedback feedback) {
        return feedbackRepository.save(feedback);
    }

    @Override
    public Feedback getFeedbackById(Long id) {
        return feedbackRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Feedback not found with id: " + id));
    }

    @Override
    public List<Feedback> getAllFeedbacks() {
        return feedbackRepository.findAll();
    }

    @Override
    public Feedback updateFeedback(Long id, Feedback updatedFeedback) {
        Feedback existingFeedback = getFeedbackById(id);
        existingFeedback.setComments(updatedFeedback.getComments());
        existingFeedback.setRating(updatedFeedback.getRating());
        existingFeedback.setMentor(updatedFeedback.getMentor());
        existingFeedback.setSubmission(updatedFeedback.getSubmission());
        return feedbackRepository.save(existingFeedback);
    }

    @Override
    public void deleteFeedback(Long id) {
        feedbackRepository.deleteById(id);
    }
}