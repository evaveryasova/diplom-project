package com.mentorship.mentorshipbackend.service.impl;

import com.mentorship.mentorshipbackend.entity.MentorshipProgram;
import com.mentorship.mentorshipbackend.repository.MentorshipProgramRepository;
import com.mentorship.mentorshipbackend.service.MentorshipProgramService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MentorshipProgramServiceImpl implements MentorshipProgramService {

    private final MentorshipProgramRepository programRepository;

    @Override
    public List<MentorshipProgram> getAllPrograms() {
        return programRepository.findAll();
    }

    @Override
    public MentorshipProgram getProgramById(Long id) {
        return programRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Program not found"));
    }

    @Override
    public MentorshipProgram createProgram(MentorshipProgram program) {
        return programRepository.save(program);
    }

    @Override
    public MentorshipProgram updateProgram(Long id, MentorshipProgram updatedProgram) {
        MentorshipProgram program = getProgramById(id);
        program.setName(updatedProgram.getName());
        program.setDescription(updatedProgram.getDescription());
        program.setStartDate(updatedProgram.getStartDate());
        program.setEndDate(updatedProgram.getEndDate());
        return programRepository.save(program);
    }

    @Override
    public void deleteProgram(Long id) {
        programRepository.deleteById(id);
    }
}