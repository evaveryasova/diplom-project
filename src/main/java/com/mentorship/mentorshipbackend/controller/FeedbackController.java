package com.mentorship.mentorshipbackend.controller;

import com.mentorship.mentorshipbackend.entity.Feedback;
import com.mentorship.mentorshipbackend.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feedbacks")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    @PreAuthorize("hasAnyRole('НАСТАВНИК', 'ПОДОПЕЧНЫЙ')")
    @PostMapping
    public ResponseEntity<Feedback> createFeedback(@RequestBody Feedback feedback) {
        return ResponseEntity.ok(feedbackService.createFeedback(feedback));
    }

    @PreAuthorize("hasAnyRole('НАСТАВНИК', 'ПОДОПЕЧНЫЙ')")
    @GetMapping("/{id}")
    public ResponseEntity<Feedback> getFeedbackById(@PathVariable Long id) {
        return ResponseEntity.ok(feedbackService.getFeedbackById(id));
    }

    @PreAuthorize("hasAnyRole('НАСТАВНИК', 'ПОДОПЕЧНЫЙ')")
    @GetMapping
    public ResponseEntity<List<Feedback>> getAllFeedbacks() {
        return ResponseEntity.ok(feedbackService.getAllFeedbacks());
    }

    @PreAuthorize("hasAnyRole('НАСТАВНИК', 'ПОДОПЕЧНЫЙ')")
    @PutMapping("/{id}")
    public ResponseEntity<Feedback> updateFeedback(@PathVariable Long id, @RequestBody Feedback feedback) {
        return ResponseEntity.ok(feedbackService.updateFeedback(id, feedback));
    }

    @PreAuthorize("hasAnyRole('НАСТАВНИК', 'АДМИНИСТРАТОР')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFeedback(@PathVariable Long id) {
        feedbackService.deleteFeedback(id);
        return ResponseEntity.noContent().build();
    }
}