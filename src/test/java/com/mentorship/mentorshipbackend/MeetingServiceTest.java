package com.mentorship.mentorshipbackend;

import com.mentorship.mentorshipbackend.dto.MeetingDTO;
import com.mentorship.mentorshipbackend.entity.Meeting;
import com.mentorship.mentorshipbackend.entity.User;
import com.mentorship.mentorshipbackend.repository.MeetingRepository;
import com.mentorship.mentorshipbackend.repository.UserRepository;
import com.mentorship.mentorshipbackend.service.impl.MeetingServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class MeetingServiceTest {

    @Mock
    private MeetingRepository meetingRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private MeetingServiceImpl meetingService;

    @Test
    void createMeeting_ShouldReturnCreatedMeetingDTO() {
        // Arrange
        MeetingDTO dto = new MeetingDTO();
        dto.setScheduledAt(LocalDateTime.now());
        dto.setMentorId(1L);
        dto.setTraineeId(2L);
        dto.setTopic("Test Topic");
        dto.setNotes("Test notes");

        User mentor = new User();
        mentor.setId(1L);

        User trainee = new User();
        trainee.setId(2L);

        Meeting savedMeeting = new Meeting();
        savedMeeting.setId(100L);
        savedMeeting.setScheduledAt(dto.getScheduledAt());
        savedMeeting.setTopic(dto.getTopic());
        savedMeeting.setNotes(dto.getNotes());
        savedMeeting.setMentor(mentor);
        savedMeeting.setTrainee(trainee);

        // Используем lenient, чтобы подавить ошибку UnnecessaryStubbing
        lenient().when(userRepository.findById(1L)).thenReturn(Optional.of(mentor));
        lenient().when(userRepository.findById(2L)).thenReturn(Optional.of(trainee));
        when(meetingRepository.save(any(Meeting.class))).thenReturn(savedMeeting);

        // Act
        MeetingDTO result = meetingService.createMeeting(dto);

        // Assert
        assertNotNull(result);
        assertEquals("Test Topic", result.getTopic());
        assertEquals(1L, result.getMentorId());
        assertEquals(2L, result.getTraineeId());
    }
}
