package com.cmc.ekyc.dto.request;

import com.cmc.ekyc.enums.Role;
import lombok.Data;

@Data
public class UserUpdateRequest {
    private String fullName;
    private String email;
    private String password; // Nếu để trống thì giữ nguyên mật khẩu cũ
    private Role role;
}