package com.cmc.ekyc.dto.request;

import com.cmc.ekyc.enums.Role;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.Pattern;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class UserUpdateRequest {
    private String fullName;
    private String email;
    private String password; // Nếu để trống thì giữ nguyên mật khẩu cũ
    private Role role;
    private String username;
    @Pattern(regexp = "^0\\d{9}$", message = "Số điện thoại phải bao gồm 10 chữ số và bắt đầu bằng số 0")
    private String phone;
}
