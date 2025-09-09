package com.mentorship.mentorshipbackend.controller;

import com.mentorship.mentorshipbackend.config.UserDetailsImpl;
import com.mentorship.mentorshipbackend.dto.RoleDTO;
import com.mentorship.mentorshipbackend.dto.UserDTO;
import com.mentorship.mentorshipbackend.mapper.UserMapper;
import com.mentorship.mentorshipbackend.service.UserService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.io.IOException;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Получить информацию о текущем авторизованном пользователе.
     */
    @GetMapping("/me")
    public UserDTO getCurrentUser(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return UserMapper.toDTO(userDetails.getUser());
    }

    /**
     * Получить список всех пользователей.
     * Доступно только администраторам и наставникам.
     */
    @PreAuthorize("hasAnyRole('АДМИНИСТРАТОР','НАСТАВНИК')")
    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    /**
     * Получить пользователя по ID.
     */
    @GetMapping("/{id}")
    public UserDTO getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    /**
     * Создать нового пользователя.
     * Доступно только администраторам.
     */
    @PreAuthorize("hasRole('АДМИНИСТРАТОР')")
    @PostMapping
    public UserDTO createUser(@RequestBody UserDTO userDTO) {
        return userService.createUser(userDTO);
    }

    /**
     * Обновить информацию о пользователе по ID.
     */
    @PutMapping("/{id}")
    public UserDTO updateUser(@PathVariable Long id, @RequestBody UserDTO userDTO) {
        return userService.updateUser(id, userDTO);
    }

    /**
     * Удалить пользователя по ID.
     * Доступно только администраторам.
     */
    @PreAuthorize("hasRole('АДМИНИСТРАТОР')")
    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }

    /**
     * Обновить роль пользователя.
     * Доступно только администраторам.
     */
    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('АДМИНИСТРАТОР')")
    public UserDTO updateUserRole(@PathVariable Long id, @RequestBody RoleDTO roleDTO) {
        return userService.updateUserRole(id, roleDTO);
    }

    /**
     * Назначить наставника подопечному.
     * Доступно только администраторам.
     */
    @PutMapping("/{traineeId}/assign-mentor")
    @PreAuthorize("hasRole('АДМИНИСТРАТОР')")
    public ResponseEntity<?> assignMentor(@PathVariable Long traineeId, @RequestParam Long mentorId) {
        userService.assignMentor(traineeId, mentorId);
        return ResponseEntity.ok("Наставник назначен");
    }

    /**
     * Загрузить фото профиля пользователя.
     */
    @PostMapping("/{id}/photo")
    public ResponseEntity<?> uploadPhoto(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        try {
            userService.updateProfilePhoto(id, file.getBytes(), file.getContentType());
            return ResponseEntity.ok("Photo uploaded");
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Upload failed");
        }
    }

    /**
     * Получить фото профиля пользователя.
     */
    @GetMapping("/{id}/photo")
    public ResponseEntity<byte[]> getPhoto(@PathVariable Long id) {
        UserDTO user = userService.getUserById(id);
        if (user.getProfilePhoto() == null) {
            return ResponseEntity.notFound().build();
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(user.getPhotoContentType()));
        return new ResponseEntity<>(user.getProfilePhoto(), headers, HttpStatus.OK);
    }
}