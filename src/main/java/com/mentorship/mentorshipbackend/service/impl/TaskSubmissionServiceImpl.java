package com.mentorship.mentorshipbackend.service.impl;

import com.mentorship.mentorshipbackend.dto.TaskSubmissionDTO;
import com.mentorship.mentorshipbackend.entity.TaskSubmission;
import com.mentorship.mentorshipbackend.mapper.TaskSubmissionMapper;
import com.mentorship.mentorshipbackend.repository.TaskSubmissionRepository;
import com.mentorship.mentorshipbackend.service.TaskSubmissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskSubmissionServiceImpl implements TaskSubmissionService {
    @Autowired
    private TaskSubmissionRepository submissionRepository;
    @Override
    public List<TaskSubmission> getAllSubmissions() {
        return submissionRepository.findAll();
    }
    @Override
    public TaskSubmission getSubmissionById(Long id) {
        return submissionRepository.findById(id).orElse(null);
    }
    @Override
    public TaskSubmission createSubmission(TaskSubmission submission) {
        submission.setSubmittedAt(java.time.LocalDateTime.now());
        return submissionRepository.save(submission);
    }
    @Override
    public TaskSubmission updateSubmission(Long id, TaskSubmission updated) {
        TaskSubmission existing = submissionRepository.findById(id).orElse(null);
        if (existing != null) {
            existing.setStatus(updated.getStatus());
            existing.setComment(updated.getComment());
            return submissionRepository.save(existing);
        }
        return null;
    }
    @Override
    public void deleteSubmission(Long id) {
        submissionRepository.deleteById(id);
    }


    @Override
    public List<TaskSubmissionDTO> getSubmissionsByMentorId(Long mentorId) {
        return submissionRepository.findAll().stream()
                .filter(submission ->
                        submission.getTrainee() != null &&
                                submission.getTrainee().getMentor() != null &&
                                submission.getTrainee().getMentor().getId().equals(mentorId)
                )
                .map(TaskSubmissionMapper::toDTO)
                .collect(Collectors.toList());
    }
}