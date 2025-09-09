package com.mentorship.mentorshipbackend.repository;

import com.mentorship.mentorshipbackend.entity.MentorshipProgram;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MentorshipProgramRepository extends JpaRepository<MentorshipProgram, Long> {
}
