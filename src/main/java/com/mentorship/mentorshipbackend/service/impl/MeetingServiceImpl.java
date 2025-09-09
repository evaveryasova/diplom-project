package com.mentorship.mentorshipbackend.service.impl;

import com.mentorship.mentorshipbackend.dto.MeetingDTO;
import com.mentorship.mentorshipbackend.entity.Meeting;
import com.mentorship.mentorshipbackend.mapper.MeetingMapper;
import com.mentorship.mentorshipbackend.repository.MeetingRepository;
import com.mentorship.mentorshipbackend.service.MeetingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MeetingServiceImpl implements MeetingService {

    private final MeetingRepository meetingRepository;

    @Override
    public MeetingDTO createMeeting(MeetingDTO meetingDTO) {
        Meeting meeting = MeetingMapper.toEntity(meetingDTO);
        return MeetingMapper.toDTO(meetingRepository.save(meeting));
    }

    @Override
    public MeetingDTO getMeetingById(Long id) {
        Meeting meeting = meetingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Meeting not found with id: " + id));
        return MeetingMapper.toDTO(meeting);
    }

    @Override
    public List<MeetingDTO> getAllMeetings() {
        return meetingRepository.findAll()
                .stream()
                .map(MeetingMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<MeetingDTO> getMeetingsByMentorId(Long mentorId) {
        return meetingRepository.findByMentorId(mentorId)
                .stream()
                .map(MeetingMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<MeetingDTO> getMeetingsByTraineeId(Long traineeId) {
        return meetingRepository.findByTraineeId(traineeId)
                .stream()
                .map(MeetingMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public MeetingDTO updateMeeting(Long id, MeetingDTO meetingDTO) {
        Meeting existing = meetingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Meeting not found with id: " + id));

        existing.setTopic(meetingDTO.getTopic());
        existing.setScheduledAt(meetingDTO.getScheduledAt());
        existing.setNotes(meetingDTO.getNotes());

        // Привязка mentor и trainee, если ID изменились
        if (meetingDTO.getMentorId() != null) {
            existing.getMentor().setId(meetingDTO.getMentorId());
        }

        if (meetingDTO.getTraineeId() != null) {
            existing.getTrainee().setId(meetingDTO.getTraineeId());
        }

        return MeetingMapper.toDTO(meetingRepository.save(existing));
    }

    @Override
    public void deleteMeeting(Long id) {
        meetingRepository.deleteById(id);
    }
}