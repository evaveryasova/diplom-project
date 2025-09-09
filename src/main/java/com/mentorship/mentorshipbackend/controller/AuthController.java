package com.mentorship.mentorshipbackend.controller;


import com.mentorship.mentorshipbackend.dto.AuthRequest;
import com.mentorship.mentorshipbackend.dto.AuthResponse;
import com.mentorship.mentorshipbackend.dto.ChangePasswordRequest;
import com.mentorship.mentorshipbackend.dto.RegisterRequest;
import com.mentorship.mentorshipbackend.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest request) {
        return authService.login(request);
    }

    @PostMapping("/change-password")
    public ResponseEntity<String> changePassword(@RequestBody ChangePasswordRequest request) {
        authService.changePassword(request);
        return ResponseEntity.ok("Password changed successfully");
    }

    @GetMapping("/encode-password")
    public String encodePassword(@RequestParam String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }
}