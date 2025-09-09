package com.mentorship.mentorshipbackend.service;

import com.mentorship.mentorshipbackend.dto.MeetingDTO;

import java.util.List;

public interface MeetingService {

    MeetingDTO createMeeting(MeetingDTO meetingDTO);

    MeetingDTO getMeetingById(Long id);

    List<MeetingDTO> getAllMeetings();

    List<MeetingDTO> getMeetingsByMentorId(Long mentorId);

    List<MeetingDTO> getMeetingsByTraineeId(Long traineeId);

    MeetingDTO updateMeeting(Long id, MeetingDTO meetingDTO);

    void deleteMeeting(Long id);
}
