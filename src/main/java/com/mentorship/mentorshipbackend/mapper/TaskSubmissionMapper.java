package com.mentorship.mentorshipbackend.mapper;

import com.mentorship.mentorshipbackend.dto.TaskSubmissionDTO;
import com.mentorship.mentorshipbackend.entity.Tasks;
import com.mentorship.mentorshipbackend.entity.TaskSubmission;
import com.mentorship.mentorshipbackend.entity.User;

public class TaskSubmissionMapper {
        public static TaskSubmissionDTO toDTO(TaskSubmission submission) {
                TaskSubmissionDTO dto = new TaskSubmissionDTO();
                dto.setId(submission.getId());

                if (submission.getTask() != null) {
                        dto.setTaskId(submission.getTask().getId());
                        dto.setTaskTitle(submission.getTask().getTitle());
                        dto.setTaskDescription(submission.getTask().getDescription());
                        dto.setTaskDeadline(submission.getTask().getDeadline());
                        dto.setTaskCreatedAt(submission.getTask().getCreatedAt());
                }

                dto.setTraineeId(submission.getTrainee() != null ? submission.getTrainee().getId() : null);
                dto.setSubmittedAt(submission.getSubmittedAt());
                dto.setStatus(submission.getStatus());
                dto.setComment(submission.getComment());
                return dto;
        }

        public static TaskSubmission toEntity(TaskSubmissionDTO dto) {
                TaskSubmission submission = new TaskSubmission();
                submission.setId(dto.getId());
                submission.setSubmittedAt(dto.getSubmittedAt());
                submission.setStatus(dto.getStatus());
                submission.setComment(dto.getComment());

                if (dto.getTaskId() != null) {
                        Tasks task = new Tasks();
                        task.setId(dto.getTaskId());
                        submission.setTask(task);
                }

                if (dto.getTraineeId() != null) {
                        User trainee = new User();
                        trainee.setId(dto.getTraineeId());
                        submission.setTrainee(trainee);
                }

                return submission;
        }
}