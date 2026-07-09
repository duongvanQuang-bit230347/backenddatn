package com.cmc.ekyc.dto.response;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CustomerResponse {
    private Long id;
    private String fullName;
    private String phone;
    private String email;
    private String cccdNumber;
    private LocalDateTime createdAt;
}