package com.mentorship.mentorshipbackend.repository;

import com.mentorship.mentorshipbackend.entity.TaskSubmission;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskSubmissionRepository extends JpaRepository<TaskSubmission, Long> {

}
