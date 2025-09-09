package com.mentorship.mentorshipbackend.service.impl;

import com.mentorship.mentorshipbackend.config.JwtService;
import com.mentorship.mentorshipbackend.config.UserDetailsServiceImpl;
import com.mentorship.mentorshipbackend.dto.*;
import com.mentorship.mentorshipbackend.entity.Role;
import com.mentorship.mentorshipbackend.entity.User;
import com.mentorship.mentorshipbackend.repository.RoleRepository;
import com.mentorship.mentorshipbackend.repository.UserRepository;
import com.mentorship.mentorshipbackend.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authManager;
    private final UserDetailsServiceImpl userDetailsService;

    /**
     * Регистрация нового пользователя.
     * Создаёт пользователя, шифрует пароль и возвращает JWT токен.
     */
    @Override
    public AuthResponse register(RegisterRequest request) {
        Role role = roleRepository.findById(request.getRoleId())
                .orElseThrow(() -> new RuntimeException("Role not found"));

        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);
        userRepository.save(user);

        // Генерация токена для нового пользователя
        var userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(userDetails);

        return new AuthResponse(token);
    }

    /**
     * Аутентификация пользователя (логин).
     * Проверка пароля и возврат JWT токена.
     */
    @Override
    public AuthResponse login(AuthRequest request) {
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        // Генерация токена после успешной аутентификации
        var userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        String token = jwtService.generateToken(userDetails);

        return new AuthResponse(token);
    }

    /**
     * Изменение пароля текущего пользователя.
     * Проверяет старый пароль и сохраняет новый.
     */
    @Override
    public void changePassword(ChangePasswordRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("Old password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }
}