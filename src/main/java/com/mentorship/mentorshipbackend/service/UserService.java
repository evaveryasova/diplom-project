package com.mentorship.mentorshipbackend.service;

import com.mentorship.mentorshipbackend.dto.RoleDTO;
import com.mentorship.mentorshipbackend.dto.UserDTO;

import java.util.List;

public interface UserService {
    List<UserDTO> getAllUsers();
    UserDTO getUserById(Long id);
    UserDTO createUser(UserDTO userDto);
    UserDTO updateUser(Long id, UserDTO userDto);
    void deleteUser(Long id);
    UserDTO updateUserRole(Long userId, RoleDTO roleDTO);
    void assignMentor(Long traineeId, Long mentorId);
    void updateProfilePhoto(Long userId, byte[] photo, String contentType);

}