package com.mentorship.mentorshipbackend.service;

import com.mentorship.mentorshipbackend.dto.MentorshipProgramDTO;
import com.mentorship.mentorshipbackend.entity.MentorshipAssignment;

import java.util.List;

import com.mentorship.mentorshipbackend.dto.MentorshipAssignmentDTO;

public interface MentorshipAssignmentService {

    List<MentorshipAssignmentDTO> getAllAssignments();

    MentorshipAssignmentDTO getAssignmentById(Long id);

    MentorshipAssignmentDTO createAssignment(MentorshipAssignmentDTO dto);

    MentorshipAssignmentDTO updateAssignment(Long id, MentorshipAssignmentDTO dto);

    void deleteAssignment(Long id);

    List<MentorshipProgramDTO> getProgramsByTrainee(Long traineeId); // если нужно

    List<MentorshipProgramDTO> getProgramsByMentor(Long mentorId);
}
