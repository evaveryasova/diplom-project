package com.mentorship.mentorshipbackend.mapper;

import com.mentorship.mentorshipbackend.dto.MentorshipAssignmentDTO;
import com.mentorship.mentorshipbackend.entity.MentorshipAssignment;
import com.mentorship.mentorshipbackend.entity.MentorshipProgram;
import com.mentorship.mentorshipbackend.entity.User;

public class MentorshipAssignmentMapper {

    public static MentorshipAssignmentDTO toDTO(MentorshipAssignment assignment) {
        MentorshipAssignmentDTO dto = new MentorshipAssignmentDTO();
        dto.setId(assignment.getId());
        dto.setProgramId(assignment.getProgram() != null ? assignment.getProgram().getId() : null);
        dto.setMentorId(assignment.getMentor() != null ? assignment.getMentor().getId() : null);
        dto.setTraineeId(assignment.getTrainee() != null ? assignment.getTrainee().getId() : null);
        dto.setAssignedAt(assignment.getAssignedAt());
        return dto;
    }

    public static MentorshipAssignment toEntity(MentorshipAssignmentDTO dto) {
        MentorshipAssignment assignment = new MentorshipAssignment();
        assignment.setId(dto.getId());
        assignment.setAssignedAt(dto.getAssignedAt());

        if (dto.getProgramId() != null) {
            MentorshipProgram program = new MentorshipProgram();
            program.setId(dto.getProgramId());
            assignment.setProgram(program);
        }

        if (dto.getMentorId() != null) {
            User mentor = new User();
            mentor.setId(dto.getMentorId());
            assignment.setMentor(mentor);
        }

        if (dto.getTraineeId() != null) {
            User trainee = new User();
            trainee.setId(dto.getTraineeId());
            assignment.setTrainee(trainee);
        }

        return assignment;
    }
}