package com.mentorship.mentorshipbackend;

import com.mentorship.mentorshipbackend.dto.MeetingDTO;
import com.mentorship.mentorshipbackend.entity.Role;
import com.mentorship.mentorshipbackend.entity.User;
import com.mentorship.mentorshipbackend.repository.MeetingRepository;
import com.mentorship.mentorshipbackend.repository.UserRepository;
import com.mentorship.mentorshipbackend.service.MeetingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class MeetingIntegrationTest {

    @Autowired
    private MeetingService meetingService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MeetingRepository meetingRepository;

    private User mentor;
    private User trainee;

    @BeforeEach
    void setUp() {
        mentor = new User();
        mentor.setFullName("Mentor");
        mentor.setEmail("mentor4@example.com");
        mentor.setPassword("mentor4_password");
        mentor.setRole(new Role(1L, "MENTOR"));
        mentor = userRepository.save(mentor);

        trainee = new User();
        trainee.setFullName("Trainee");
        trainee.setEmail("trainee4@example.com");
        trainee.setPassword("trainee4_password");
        trainee.setRole(new Role(2L, "TRAINEE"));
        trainee = userRepository.save(trainee);
    }

    @Test
    void createMeeting_ShouldSaveAndReturnCorrectData() {
        MeetingDTO dto = new MeetingDTO();
        dto.setMentorId(mentor.getId());
        dto.setTraineeId(trainee.getId());
        dto.setScheduledAt(LocalDateTime.now().plusDays(2));
        dto.setTopic("Наставничество");
        dto.setNotes("План развития");

        MeetingDTO created = meetingService.createMeeting(dto);

        assertNotNull(created.getId());
        assertEquals("Наставничество", created.getTopic());
        assertEquals(mentor.getId(), created.getMentorId());
        assertEquals(trainee.getId(), created.getTraineeId());
    }
}