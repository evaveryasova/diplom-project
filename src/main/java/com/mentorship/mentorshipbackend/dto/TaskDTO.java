package com.mentorship.mentorshipbackend.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class TaskDTO {
    private Long id;
    private String title;
    private String description;
    private LocalDate deadline;
    private LocalDateTime createdAt;
    private Long programId;
    private Long mentorId;
    private String traineeName;
}