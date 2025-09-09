package com.mentorship.mentorshipbackend.mapper;

import com.mentorship.mentorshipbackend.dto.UserDTO;
import com.mentorship.mentorshipbackend.entity.User;
import com.mentorship.mentorshipbackend.entity.Role;
import org.springframework.stereotype.Component;

public class UserMapper {

    public static UserDTO toDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setRoleId(user.getRole() != null ? user.getRole().getId() : null);
        dto.setCreatedAt(user.getCreatedAt());
        dto.setProfilePhoto(user.getProfilePhoto());
        dto.setPhotoContentType(user.getPhotoContentType());

        if (user.getRole() != null) {
            dto.setRoleName(user.getRole().getName());
        }

        if (user.getMentor() != null) {
            dto.setMentor_id(user.getMentor().getId());
            dto.setMentorFullName(user.getMentor().getFullName());
        }

        return dto;
    }

    public static User toEntity(UserDTO dto) {
        User user = new User();

        if (dto.getId() != null) {
            user.setId(dto.getId());
        }

        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());
        user.setProfilePhoto(dto.getProfilePhoto());
        user.setPhotoContentType(dto.getPhotoContentType());

        if (dto.getRoleId() != null) {
            Role role = new Role();
            role.setId(dto.getRoleId());
            user.setRole(role);
        }

        if (dto.getMentor_id() != null) {
            User mentor = new User();
            mentor.setId(dto.getMentor_id());
            user.setMentor(mentor);
        }

        return user;
    }
}