package com.cmc.ekyc.service;

import com.cmc.ekyc.dto.request.UserCreateRequest;
import com.cmc.ekyc.dto.request.UserUpdateRequest;
import com.cmc.ekyc.dto.response.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    UserResponse createUser(UserCreateRequest request);
    UserResponse updateUser(Long id, UserUpdateRequest request);
    UserResponse getUserById(Long id);
    Page<UserResponse> getAllUsers(String keyword, Pageable pageable);
    void deleteUser(Long id);
}