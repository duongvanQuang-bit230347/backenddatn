package com.cmc.ekyc.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AiOcrResponse {
    private String idNumber;          // "001205016122"
    private String fullName;          // "PHAM MINH QUAN"
    private String dateOfBirth;       // "04/09/2005"
    private String gender;            // "Nam"
    private String nationality;       // "Viet Nam"
    private String placeOfOrigin;     // Quê quán
    private String placeOfResidence;  // Nơi thường trú
    private String dateOfExpiry;      // Đổi từ expiryDate thành dateOfExpiry ("04/09/2030")
}