package com.mentorship.mentorshipbackend.controller;

import com.mentorship.mentorshipbackend.dto.MentorshipAssignmentDTO;
import com.mentorship.mentorshipbackend.dto.MentorshipProgramDTO;
import com.mentorship.mentorshipbackend.entity.MentorshipAssignment;
import com.mentorship.mentorshipbackend.exception.ResourceNotFoundException;
import com.mentorship.mentorshipbackend.repository.MentorshipProgramRepository;
import com.mentorship.mentorshipbackend.service.MentorshipAssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
public class MentorshipAssignmentController {

    private final MentorshipAssignmentService assignmentService;
    private final MentorshipProgramRepository programRepository;

    @PreAuthorize("hasAnyRole('АДМИНИСТРАТОР','НАСТАВНИК')")
    @PostMapping
    public MentorshipAssignmentDTO createAssignment(@RequestBody MentorshipAssignmentDTO dto) {
        return assignmentService.createAssignment(dto);
    }

    @PreAuthorize("hasAnyRole('АДМИНИСТРАТОР','НАСТАВНИК')")
    @GetMapping
    public List<MentorshipAssignmentDTO> getAllAssignments() {
        return assignmentService.getAllAssignments();
    }

    @PreAuthorize("hasRole('АДМИНИСТРАТОР')")
    @GetMapping("/{id}")
    public MentorshipAssignmentDTO getAssignmentById(@PathVariable Long id) {
        return assignmentService.getAssignmentById(id);
    }

    @PreAuthorize("hasRole('АДМИНИСТРАТОР')")
    @PutMapping("/{id}")
    public MentorshipAssignmentDTO updateAssignment(@PathVariable Long id, @RequestBody MentorshipAssignmentDTO dto) {
        return assignmentService.updateAssignment(id, dto);
    }

    @PreAuthorize("hasRole('АДМИНИСТРАТОР')")
    @DeleteMapping("/{id}")
    public void deleteAssignment(@PathVariable Long id) {
        assignmentService.deleteAssignment(id);
    }


    @GetMapping("/trainee/{traineeId}/programs")
    public List<MentorshipProgramDTO> getProgramsByTrainee(@PathVariable Long traineeId) {
        return assignmentService.getProgramsByTrainee(traineeId);
    }


    @GetMapping("/mentor/{mentorId}/programs")
    public List<MentorshipProgramDTO> getProgramsByMentor(@PathVariable Long mentorId) {
        return assignmentService.getProgramsByMentor(mentorId);
    }
}