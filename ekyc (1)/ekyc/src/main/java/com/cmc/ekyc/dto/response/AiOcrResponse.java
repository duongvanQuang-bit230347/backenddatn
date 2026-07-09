package com.cmc.ekyc.dto.response;

import lombok.Data;

@Data
public class AiOcrResponse {
    private String cccdNumber;
    private String fullName;
    private String dateOfBirth;
    private String gender;
    private String nationality;
    private String placeOfOrigin;
    private String placeOfResidence;
    private String expiryDate;
}