package com.mentorship.mentorshipbackend.controller;

import com.mentorship.mentorshipbackend.config.UserDetailsImpl;
import com.mentorship.mentorshipbackend.dto.TaskSubmissionDTO;
import com.mentorship.mentorshipbackend.entity.TaskSubmission;
import com.mentorship.mentorshipbackend.entity.User;
import com.mentorship.mentorshipbackend.service.TaskSubmissionService;
import com.mentorship.mentorshipbackend.service.impl.TaskSubmissionServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/submissions")
public class TaskSubmissionController {

    @Autowired
    private TaskSubmissionService submissionService;
    @Autowired
    private TaskSubmissionServiceImpl taskSubmissionServiceImpl;

    @GetMapping
    public List<TaskSubmission> getAllSubmissions() {
        return submissionService.getAllSubmissions();
    }

    @PreAuthorize("hasAnyRole('АДМИНИСТРАТОР', 'НАСТАВНИК')")
    @GetMapping("/{id}")
    public TaskSubmission getSubmissionById(@PathVariable Long id) {
        return submissionService.getSubmissionById(id);
    }

    @PreAuthorize("hasRole('ПОДОПЕЧНЫЙ')")
    @PostMapping
    public TaskSubmission createSubmission(@RequestBody TaskSubmission submission) {
        return submissionService.createSubmission(submission);
    }

    @PutMapping("/{id}")
    public TaskSubmission updateSubmission(@PathVariable Long id, @RequestBody TaskSubmission submission) {
        return submissionService.updateSubmission(id, submission);
    }

    @PreAuthorize("hasAnyRole('НАСТАВНИК', 'АДМИНИСТРАТОР')")
    @DeleteMapping("/{id}")
    public void deleteSubmission(@PathVariable Long id) {
        submissionService.deleteSubmission(id);
    }

    @GetMapping("/mentor")
    public ResponseEntity<List<TaskSubmissionDTO>> getSubmissionsByMentor(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        Long mentorId = userDetails.getUser().getId();
        List<TaskSubmissionDTO> submissions = taskSubmissionServiceImpl.getSubmissionsByMentorId(mentorId);
        return ResponseEntity.ok(submissions);
    }
}