package com.mentorship.mentorshipbackend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * Представляет программу наставничества, включающую задачи и участников.
 */
@Entity
@Table(name = "mentorship_programs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MentorshipProgram {

    /** Уникальный идентификатор программы */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Название программы */
    @Column(nullable = false)
    private String name;

    /** Описание содержания и целей программы */
    private String description;

    /** Дата начала программы */
    @Column(name = "start_date")
    private LocalDate startDate;

    /** Дата окончания программы */
    @Column(name = "end_date")
    private LocalDate endDate;
}