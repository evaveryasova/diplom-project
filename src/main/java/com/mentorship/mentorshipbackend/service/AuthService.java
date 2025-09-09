package com.mentorship.mentorshipbackend.service;

import com.mentorship.mentorshipbackend.dto.AuthRequest;
import com.mentorship.mentorshipbackend.dto.AuthResponse;
import com.mentorship.mentorshipbackend.dto.ChangePasswordRequest;
import com.mentorship.mentorshipbackend.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(AuthRequest request);
    void changePassword(ChangePasswordRequest request);
}