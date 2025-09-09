package com.mentorship.mentorshipbackend.dto;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class MeetingDTO {
    private Long id;
    private Long mentorId;
    private Long traineeId;
    private String topic;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime scheduledAt;
    private String notes;
}

