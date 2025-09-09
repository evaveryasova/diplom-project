package com.mentorship.mentorshipbackend.service;

import com.mentorship.mentorshipbackend.dto.TaskSubmissionDTO;
import com.mentorship.mentorshipbackend.entity.TaskSubmission;
import java.util.List;

public interface TaskSubmissionService {
    List<TaskSubmission> getAllSubmissions();
    TaskSubmission getSubmissionById(Long id);
    TaskSubmission createSubmission(TaskSubmission submission);
    TaskSubmission updateSubmission(Long id, TaskSubmission submission);
    void deleteSubmission(Long id);
    List<TaskSubmissionDTO> getSubmissionsByMentorId(Long mentorId);

}