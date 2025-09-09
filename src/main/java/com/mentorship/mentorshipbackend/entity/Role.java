package com.mentorship.mentorshipbackend.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Сущность, представляющая роль пользователя в системе (например, наставник или обучаемый).
 */
@Entity
@Table(name = "roles")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Role {

    /** Уникальный идентификатор роли */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Название роли (например, "MENTOR", "TRAINEE") */
    @Column(nullable = false, unique = true)
    private String name;
}