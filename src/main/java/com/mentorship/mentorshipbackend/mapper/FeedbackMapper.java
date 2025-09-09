package com.mentorship.mentorshipbackend.mapper;

import com.mentorship.mentorshipbackend.dto.FeedbackDTO;
import com.mentorship.mentorshipbackend.entity.Feedback;
import com.mentorship.mentorshipbackend.entity.TaskSubmission;
import com.mentorship.mentorshipbackend.entity.User;

public class FeedbackMapper {

    public static FeedbackDTO toDTO(Feedback feedback) {
        FeedbackDTO dto = new FeedbackDTO();
        dto.setId(feedback.getId());
        dto.setComments(feedback.getComments());
        dto.setCreatedAt(feedback.getCreatedAt());
        dto.setRating(feedback.getRating());
        dto.setMentorId(feedback.getMentor() != null ? feedback.getMentor().getId() : null);
        dto.setSubmissionId(feedback.getSubmission() != null ? feedback.getSubmission().getId() : null);
        return dto;
    }

    public static Feedback toEntity(FeedbackDTO dto) {
        Feedback feedback = new Feedback();
        feedback.setId(dto.getId());
        feedback.setComments(dto.getComments());
        feedback.setCreatedAt(dto.getCreatedAt());
        feedback.setRating(dto.getRating());

        // Здесь мы устанавливаем только ID, остальное можно подтянуть в сервисе
        if (dto.getMentorId() != null) {
            User mentor = new User();
            mentor.setId(dto.getMentorId());
            feedback.setMentor(mentor);
        }

        if (dto.getSubmissionId() != null) {
            TaskSubmission submission = new TaskSubmission();
            submission.setId(dto.getSubmissionId());
            feedback.setSubmission(submission);
        }

        return feedback;
    }
}