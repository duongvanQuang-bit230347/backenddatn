package com.cmc.ekyc.dto.request;

import lombok.Data;

@Data
public class CustomerUpdateRequest {
    private String fullName;
    private String phone;
    private String email;
    private String cccdNumber;
    private String dateOfBirth;
    private String gender;
    private String nationality;
    private String placeOfOrigin;
    private String placeOfResidence;
}