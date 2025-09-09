package com.mentorship.mentorshipbackend.service.impl;

import com.mentorship.mentorshipbackend.dto.MentorshipAssignmentDTO;
import com.mentorship.mentorshipbackend.dto.MentorshipProgramDTO;
import com.mentorship.mentorshipbackend.entity.MentorshipAssignment;
import com.mentorship.mentorshipbackend.entity.MentorshipProgram;
import com.mentorship.mentorshipbackend.entity.User;
import com.mentorship.mentorshipbackend.exception.ResourceNotFoundException;
import com.mentorship.mentorshipbackend.mapper.MentorshipAssignmentMapper;
import com.mentorship.mentorshipbackend.repository.MentorshipAssignmentRepository;
import com.mentorship.mentorshipbackend.repository.MentorshipProgramRepository;
import com.mentorship.mentorshipbackend.repository.UserRepository;
import com.mentorship.mentorshipbackend.service.MentorshipAssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MentorshipAssignmentServiceImpl implements MentorshipAssignmentService {

    private final MentorshipAssignmentRepository assignmentRepository;
    private final MentorshipProgramRepository programRepository;
    private final UserRepository userRepository;

    @Override
    public List<MentorshipAssignmentDTO> getAllAssignments() {
        return assignmentRepository.findAll().stream()
                .map(MentorshipAssignmentMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public MentorshipAssignmentDTO getAssignmentById(Long id) {
        MentorshipAssignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment", "id", id));
        return MentorshipAssignmentMapper.toDTO(assignment);
    }

    @Override
    public MentorshipAssignmentDTO createAssignment(MentorshipAssignmentDTO dto) {
        MentorshipAssignment assignment = new MentorshipAssignment();
        MentorshipProgram program = programRepository.findById(dto.getProgramId())
                .orElseThrow(() -> new ResourceNotFoundException("Program", "id", dto.getProgramId()));
        User mentor = userRepository.findById(dto.getMentorId())
                .orElseThrow(() -> new ResourceNotFoundException("Mentor", "id", dto.getMentorId()));
        User trainee = userRepository.findById(dto.getTraineeId())
                .orElseThrow(() -> new ResourceNotFoundException("Trainee", "id", dto.getTraineeId()));

        assignment.setProgram(program);
        assignment.setMentor(mentor);
        assignment.setTrainee(trainee);

        return MentorshipAssignmentMapper.toDTO(assignmentRepository.save(assignment));
    }

    @Override
    public MentorshipAssignmentDTO updateAssignment(Long id, MentorshipAssignmentDTO dto) {
        MentorshipAssignment existing = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment", "id", id));

        MentorshipProgram program = programRepository.findById(dto.getProgramId())
                .orElseThrow(() -> new ResourceNotFoundException("Program", "id", dto.getProgramId()));
        User mentor = userRepository.findById(dto.getMentorId())
                .orElseThrow(() -> new ResourceNotFoundException("Mentor", "id", dto.getMentorId()));
        User trainee = userRepository.findById(dto.getTraineeId())
                .orElseThrow(() -> new ResourceNotFoundException("Trainee", "id", dto.getTraineeId()));

        existing.setProgram(program);
        existing.setMentor(mentor);
        existing.setTrainee(trainee);

        return MentorshipAssignmentMapper.toDTO(assignmentRepository.save(existing));
    }

    @Override
    public void deleteAssignment(Long id) {
        assignmentRepository.deleteById(id);
    }

    @Override
    public List<MentorshipProgramDTO> getProgramsByTrainee(Long traineeId) {
        List<MentorshipAssignment> assignments = assignmentRepository.findAll().stream()
                .filter(a -> a.getTrainee().getId().equals(traineeId))
                .collect(Collectors.toList());

        return assignments.stream()
                .map(MentorshipAssignment::getProgram)
                .distinct()
                .map(program -> {
                    MentorshipProgramDTO dto = new MentorshipProgramDTO();
                    dto.setId(program.getId());
                    dto.setName(program.getName());
                    dto.setDescription(program.getDescription());
                    dto.setStartDate(program.getStartDate());
                    dto.setEndDate(program.getEndDate());
                    return dto;
                })
                .collect(Collectors.toList());
    }
    @Override
    public List<MentorshipProgramDTO> getProgramsByMentor(Long mentorId) {
        List<MentorshipAssignment> assignments = assignmentRepository.findAll().stream()
                .filter(a -> a.getMentor().getId().equals(mentorId))
                .collect(Collectors.toList());

        return assignments.stream()
                .map(MentorshipAssignment::getProgram)
                .distinct()
                .map(program -> {
                    MentorshipProgramDTO dto = new MentorshipProgramDTO();
                    dto.setId(program.getId());
                    dto.setName(program.getName());
                    dto.setDescription(program.getDescription());
                    dto.setStartDate(program.getStartDate());
                    dto.setEndDate(program.getEndDate());
                    return dto;
                })
                .collect(Collectors.toList());
    }
}