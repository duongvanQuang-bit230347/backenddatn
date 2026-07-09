package com.cmc.ekyc.service;

import com.cmc.ekyc.dto.request.AuthRequest;
import com.cmc.ekyc.dto.request.RegisterRequest;
import com.cmc.ekyc.dto.response.AuthResponse;
import com.cmc.ekyc.dto.response.UserResponse;

public interface AuthService {
    UserResponse register(RegisterRequest request);
    AuthResponse login(AuthRequest request);
}