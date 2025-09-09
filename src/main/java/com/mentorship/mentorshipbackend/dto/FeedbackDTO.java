package com.mentorship.mentorshipbackend.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FeedbackDTO {
    private Long id;
    private String comments;
    private LocalDateTime createdAt;
    private Integer rating;
    private Long mentorId;
    private Long submissionId;
}
