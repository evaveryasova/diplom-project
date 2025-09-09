package com.mentorship.mentorshipbackend.service;

import com.mentorship.mentorshipbackend.entity.MentorshipProgram;

import java.util.List;

public interface MentorshipProgramService {
    List<MentorshipProgram> getAllPrograms();
    MentorshipProgram getProgramById(Long id);
    MentorshipProgram createProgram(MentorshipProgram program);
    MentorshipProgram updateProgram(Long id, MentorshipProgram updatedProgram);
    void deleteProgram(Long id);
}