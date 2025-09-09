package com.mentorship.mentorshipbackend.mapper;

import com.mentorship.mentorshipbackend.dto.MeetingDTO;
import com.mentorship.mentorshipbackend.entity.Meeting;
import com.mentorship.mentorshipbackend.entity.User;

public class MeetingMapper {

    public static MeetingDTO toDTO(Meeting meeting) {
        MeetingDTO dto = new MeetingDTO();
        dto.setId(meeting.getId());
        dto.setMentorId(meeting.getMentor().getId());
        dto.setTraineeId(meeting.getTrainee().getId());
        dto.setTopic(meeting.getTopic());
        dto.setScheduledAt(meeting.getScheduledAt());
        dto.setNotes(meeting.getNotes());
        return dto;
    }

    public static Meeting toEntity(MeetingDTO dto) {
        Meeting meeting = new Meeting();

        meeting.setId(dto.getId());

        User mentor = new User();
        mentor.setId(dto.getMentorId());
        meeting.setMentor(mentor);

        User trainee = new User();
        trainee.setId(dto.getTraineeId());
        meeting.setTrainee(trainee);

        meeting.setTopic(dto.getTopic());
        meeting.setScheduledAt(dto.getScheduledAt());
        meeting.setNotes(dto.getNotes());

        return meeting;
    }
}