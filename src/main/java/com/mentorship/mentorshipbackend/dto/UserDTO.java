package com.mentorship.mentorshipbackend.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserDTO {
    private Long id;
    private String fullName;
    private String email;
    private String roleName;
    private Long roleId;
    private Long mentor_id;
    private LocalDateTime createdAt;
    private byte[] profilePhoto;
    private String photoContentType;
    private String password;
    private String mentorFullName;
}


