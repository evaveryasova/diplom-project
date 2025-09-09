package com.mentorship.mentorshipbackend;

import com.mentorship.mentorshipbackend.config.JwtService;
import com.mentorship.mentorshipbackend.config.UserDetailsImpl;
import com.mentorship.mentorshipbackend.config.UserDetailsServiceImpl;
import com.mentorship.mentorshipbackend.dto.AuthResponse;
import com.mentorship.mentorshipbackend.dto.RegisterRequest;
import com.mentorship.mentorshipbackend.entity.Role;
import com.mentorship.mentorshipbackend.entity.User;
import com.mentorship.mentorshipbackend.repository.RoleRepository;
import com.mentorship.mentorshipbackend.repository.UserRepository;
import com.mentorship.mentorshipbackend.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserDetailsServiceImpl userDetailsService;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void register_WithValidRequest_ShouldReturnAuthResponse() {
        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Test User");
        request.setEmail("test@example.com");
        request.setPassword("Password123!");
        request.setRoleId(1L);

        Role role = new Role(1L, "USER");
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setFullName("Test User");
        savedUser.setEmail("test@example.com");
        savedUser.setPassword("encodedPassword");
        savedUser.setRole(role);

        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(userDetailsService.loadUserByUsername("test@example.com"))
                .thenReturn(new UserDetailsImpl(savedUser));
        when(jwtService.generateToken(any(UserDetails.class))).thenReturn("mock-jwt-token");

        // Act
        AuthResponse response = authService.register(request);

        // Assert
        assertNotNull(response);
        assertEquals("mock-jwt-token", response.getToken());

        verify(userRepository).save(any(User.class));
        verify(passwordEncoder).encode("Password123!");
        verify(jwtService).generateToken(any(UserDetails.class));
    }
}