package com.mentorship.mentorshipbackend.repository;

import com.mentorship.mentorshipbackend.entity.Meeting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MeetingRepository extends JpaRepository<Meeting, Long> {
    List<Meeting> findByMentorId(Long mentorId);
    List<Meeting> findByTraineeId(Long traineeId);
}