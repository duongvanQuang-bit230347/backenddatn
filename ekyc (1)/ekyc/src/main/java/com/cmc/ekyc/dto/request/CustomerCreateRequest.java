package com.cmc.ekyc.dto.request;

import lombok.Data;

@Data
public class CustomerCreateRequest {
    private String fullName;
    private String email;
    private String phone;
    private Long cccdId;
}