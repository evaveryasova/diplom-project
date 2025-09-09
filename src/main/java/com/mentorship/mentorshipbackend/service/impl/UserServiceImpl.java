package com.mentorship.mentorshipbackend.service.impl;

import com.mentorship.mentorshipbackend.dto.RoleDTO;
import com.mentorship.mentorshipbackend.dto.UserDTO;
import com.mentorship.mentorshipbackend.entity.Role;
import com.mentorship.mentorshipbackend.entity.User;
import com.mentorship.mentorshipbackend.exception.ResourceNotFoundException;
import com.mentorship.mentorshipbackend.mapper.UserMapper;
import com.mentorship.mentorshipbackend.repository.RoleRepository;
import com.mentorship.mentorshipbackend.repository.UserRepository;
import com.mentorship.mentorshipbackend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Получить список всех пользователей.
     */
    @Override
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Получить пользователя по ID.
     */
    @Override
    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return UserMapper.toDTO(user);
    }

    /**
     * Создание нового пользователя.
     */
    @Override
    public UserDTO createUser(UserDTO userDTO) {
        Role role = roleRepository.findById(userDTO.getRoleId())
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", userDTO.getRoleId()));
        User user = UserMapper.toEntity(userDTO);
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        user.setRole(role);
        return UserMapper.toDTO(userRepository.save(user));
    }

    /**
     * Обновить пользователя по ID.
     */
    @Override
    public UserDTO updateUser(Long id, UserDTO userDTO) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        existing.setFullName(userDTO.getFullName());
        existing.setEmail(userDTO.getEmail());

        if (userDTO.getRoleId() != null) {
            Role role = roleRepository.findById(userDTO.getRoleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Role", "id", userDTO.getRoleId()));
            existing.setRole(role);
        }

        return UserMapper.toDTO(userRepository.save(existing));
    }

    /**
     * Обновить роль пользователя.
     */
    @Override
    public UserDTO updateUserRole(Long userId, RoleDTO roleDTO) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));

        Role newRole = roleRepository.findByName(roleDTO.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Роль не найдена"));

        user.setRole(newRole);
        userRepository.save(user);

        return UserMapper.toDTO(user);
    }

    /**
     * Назначить наставника подопечному.
     */
    @Override
    public void assignMentor(Long traineeId, Long mentorId) {
        User trainee = userRepository.findById(traineeId)
                .orElseThrow(() -> new ResourceNotFoundException("Подопечный не найден"));

        User mentor = userRepository.findById(mentorId)
                .orElseThrow(() -> new ResourceNotFoundException("Наставник не найден"));

        if (!mentor.getRole().getName().equalsIgnoreCase("Наставник")) {
            throw new IllegalArgumentException("Пользователь не является наставником");
        }

        trainee.setMentor(mentor);
        userRepository.save(trainee);
    }

    /**
     * Удалить пользователя по ID.
     */
    @Override
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    /**
     * Обновить фото профиля пользователя.
     */
    @Override
    public void updateProfilePhoto(Long userId, byte[] photo, String contentType) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setProfilePhoto(photo);
        user.setPhotoContentType(contentType);
        userRepository.save(user);
    }
}