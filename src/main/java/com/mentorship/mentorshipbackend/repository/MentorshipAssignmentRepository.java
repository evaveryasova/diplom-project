package com.mentorship.mentorshipbackend.repository;

import com.mentorship.mentorshipbackend.entity.MentorshipAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MentorshipAssignmentRepository extends JpaRepository<MentorshipAssignment, Long> {
}