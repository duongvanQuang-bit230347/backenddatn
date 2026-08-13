package com.cmc.ekyc.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CustomerCreateRequest {

    @NotBlank(message = "Họ và tên không được để trống")
    private String fullName;

    @Pattern(
            regexp = "^[a-zA-Z0-9._%+-]+@gmail\\.com$",
            message = "Email bắt buộc phải có đuôi @gmail.com (Ví dụ: customer@gmail.com)"
    )
    private String email;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(
            regexp = "^0\\d{9}$",
            message = "Số điện thoại bắt buộc phải gồm đúng 10 chữ số và bắt đầu bằng số 0 (Ví dụ: 0912345678)"
    )
    private String phone;

    private Long cccdId;
}