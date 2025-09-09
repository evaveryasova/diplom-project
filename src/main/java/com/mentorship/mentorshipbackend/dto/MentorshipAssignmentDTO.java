package com.mentorship.mentorshipbackend.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MentorshipAssignmentDTO {
    private Long id;
    private Long programId;
    private Long mentorId;
    private Long traineeId;
    private LocalDateTime assignedAt;
}