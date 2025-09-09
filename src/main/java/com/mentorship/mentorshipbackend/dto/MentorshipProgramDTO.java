package com.mentorship.mentorshipbackend.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class MentorshipProgramDTO {
    private Long id;
    private String name;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
}