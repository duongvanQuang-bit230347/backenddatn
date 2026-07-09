package com.cmc.ekyc.controller;

import com.cmc.ekyc.common.ApiResponse;
import com.cmc.ekyc.dto.request.AuthRequest;
import com.cmc.ekyc.dto.request.RegisterRequest;
import com.cmc.ekyc.dto.response.AuthResponse;
import com.cmc.ekyc.dto.response.UserResponse;
import com.cmc.ekyc.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse responseData = authService.register(request);
        ApiResponse<UserResponse> apiResponse = ApiResponse.<UserResponse>builder()
                .success(true)
                .message("Đăng ký tài khoản nhân viên thành công")
                .data(responseData)
                .build();
        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody AuthRequest request) {
        AuthResponse responseData = authService.login(request);
        ApiResponse<AuthResponse> apiResponse = ApiResponse.<AuthResponse>builder()
                .success(true)
                .message("Đăng nhập hệ thống thành công")
                .data(responseData)
                .build();
        return ResponseEntity.ok(apiResponse);
    }
}