package com.mentorship.mentorshipbackend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Представляет отправку задания обучаемым пользователем.
 */
@Entity
@Table(name = "task_submissions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskSubmission {

    /** Уникальный идентификатор отправки */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Ссылка на задание, которое было выполнено */
    @ManyToOne
    @JoinColumn(name = "task_id", nullable = false)
    private Tasks task;

    /** Обучаемый, который отправил задание */
    @ManyToOne
    @JoinColumn(name = "trainee_id", nullable = false)
    private User trainee;

    /** Время отправки задания */
    private LocalDateTime submittedAt;

    /** Статус отправки: PENDING, APPROVED или REJECTED */
    private String status = "PENDING"; // PENDING, APPROVED, REJECTED

    /** Комментарий к отправке (например, от наставника) */
    private String comment;
}