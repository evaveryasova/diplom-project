package com.mentorship.mentorshipbackend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "mentorship_assignments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MentorshipAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "program_id", nullable = false)
    private MentorshipProgram program;

    @ManyToOne
    @JoinColumn(name = "mentor_id", nullable = false)
    private User mentor;

    @ManyToOne
    @JoinColumn(name = "trainee_id", nullable = false)
    private User trainee;

    @Column(name = "assigned_at")
    private LocalDateTime assignedAt = LocalDateTime.now();
}