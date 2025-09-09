package com.mentorship.mentorshipbackend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    /** Уникальный идентификатор пользователя */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /** Полное имя пользователя */
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;
    /** Адрес электронной почты (должен быть уникальным) */
    @Column(nullable = false, unique = true, length = 100)
    private String email;
    /** Хэшированный пароль пользователя */
    @Column(nullable = false)
    private String password;
    /** Роль, назначенная пользователю */
    @ToString.Exclude
    @ManyToOne
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;
    /** Дата и время создания пользователя */
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    /** Автоматически устанавливает дату и время создания перед сохранением.**/
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
    /**Назначенный наставник, если роль - подопечный**/
    @ManyToOne
    @JoinColumn(name = "mentor_id", nullable = true)
    private User mentor;
    /** Фото профиля в виде массива байт */
    @Column(name = "profile_photo", nullable = true)
    private byte[] profilePhoto;
    /** MIME-тип фотографии профиля */
    @Column(name = "photo_content_type", nullable = true)
    private String photoContentType;
}