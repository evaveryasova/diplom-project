package com.mentorship.mentorshipbackend;

import com.mentorship.mentorshipbackend.dto.MentorshipAssignmentDTO;
import com.mentorship.mentorshipbackend.dto.MentorshipProgramDTO;
import com.mentorship.mentorshipbackend.entity.MentorshipAssignment;
import com.mentorship.mentorshipbackend.entity.MentorshipProgram;
import com.mentorship.mentorshipbackend.entity.User;
import com.mentorship.mentorshipbackend.repository.MentorshipAssignmentRepository;
import com.mentorship.mentorshipbackend.repository.MentorshipProgramRepository;
import com.mentorship.mentorshipbackend.repository.UserRepository;
import com.mentorship.mentorshipbackend.service.impl.MentorshipAssignmentServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MentorshipAssignmentServiceTest {

    @Mock
    private MentorshipAssignmentRepository assignmentRepository;

    @Mock
    private MentorshipProgramRepository programRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private MentorshipAssignmentServiceImpl assignmentService;

    @Test
    void createAssignment_ShouldReturnCreatedDTO() {
        // Arrange
        MentorshipAssignmentDTO dto = new MentorshipAssignmentDTO();
        dto.setProgramId(1L);
        dto.setMentorId(2L);
        dto.setTraineeId(3L);

        MentorshipProgram mockProgram = new MentorshipProgram();
        mockProgram.setId(1L);

        User mentor = new User();
        mentor.setId(2L);

        User trainee = new User();
        trainee.setId(3L);

        MentorshipAssignment assignment = new MentorshipAssignment();
        assignment.setId(10L);
        assignment.setProgram(mockProgram);
        assignment.setMentor(mentor);
        assignment.setTrainee(trainee);

        when(programRepository.findById(1L)).thenReturn(Optional.of(mockProgram));
        when(userRepository.findById(2L)).thenReturn(Optional.of(mentor));
        when(userRepository.findById(3L)).thenReturn(Optional.of(trainee));
        when(assignmentRepository.save(any(MentorshipAssignment.class))).thenReturn(assignment);

        // Act
        MentorshipAssignmentDTO result = assignmentService.createAssignment(dto);

        // Assert
        assertNotNull(result);
        assertEquals(10L, result.getId());
    }
}
