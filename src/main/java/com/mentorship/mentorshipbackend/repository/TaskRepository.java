package com.mentorship.mentorshipbackend.repository;

import com.mentorship.mentorshipbackend.entity.Tasks;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Tasks, Long> {
}
