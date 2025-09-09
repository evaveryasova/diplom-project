package com.mentorship.mentorshipbackend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Сущность, представляющая задачу в рамках программы наставничества.
 */
@Entity
@Table(name = "tasks")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Tasks {

    /** Уникальный идентификатор задачи */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Программа наставничества, к которой относится задача */
    @ManyToOne
    @JoinColumn(name = "program_id", nullable = false)
    private MentorshipProgram program;

    /** Заголовок задачи */
    @Column(nullable = false)
    private String title;

    /** Описание задачи */
    private String description;

    /** Дедлайн выполнения задачи */
    private LocalDate deadline;

    /** Дата и время создания задачи */
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    /** Наставник, назначивший задачу */
    @ManyToOne
    @JoinColumn(name = "mentor_id")
    private User mentor;

    /** Обучаемый, которому назначена задача */
    @ManyToOne
    @JoinColumn(name = "trainee_id")
    private User trainee;
}