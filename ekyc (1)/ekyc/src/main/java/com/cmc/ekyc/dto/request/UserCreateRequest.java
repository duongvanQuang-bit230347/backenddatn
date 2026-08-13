package com.cmc.ekyc.dto.request;

import com.cmc.ekyc.enums.Role;
import lombok.Data;

@Data
public class UserCreateRequest {
    private String username;
    private String password;
    private String fullName;
    private String email;
    private Role role;
}