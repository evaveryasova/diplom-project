package com.mentorship.mentorshipbackend.mapper;

import com.mentorship.mentorshipbackend.dto.MentorshipProgramDTO;
import com.mentorship.mentorshipbackend.entity.MentorshipProgram;

public class MentorshipProgramMapper {

    public static MentorshipProgramDTO toDTO(MentorshipProgram program) {
        MentorshipProgramDTO dto = new MentorshipProgramDTO();
        dto.setId(program.getId());
        dto.setName(program.getName());
        dto.setDescription(program.getDescription());
        dto.setStartDate(program.getStartDate());
        dto.setEndDate(program.getEndDate());
        return dto;
    }

    public static MentorshipProgram toEntity(MentorshipProgramDTO dto) {
        MentorshipProgram program = new MentorshipProgram();
        program.setId(dto.getId());
        program.setName(dto.getName());
        program.setDescription(dto.getDescription());
        program.setStartDate(dto.getStartDate());
        program.setEndDate(dto.getEndDate());
        return program;
    }
}
