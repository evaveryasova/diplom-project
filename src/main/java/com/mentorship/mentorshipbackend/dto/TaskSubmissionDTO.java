package com.mentorship.mentorshipbackend.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class TaskSubmissionDTO {
    private Long id;
    private Long taskId;
    private String taskTitle;
    private String taskDescription;
    private LocalDate taskDeadline;
    private LocalDateTime taskCreatedAt;

    private Long traineeId;
    private LocalDateTime submittedAt;
    private String status;
    private String comment;
}