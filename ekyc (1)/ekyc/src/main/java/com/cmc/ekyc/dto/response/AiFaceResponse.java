package com.cmc.ekyc.dto.response;

import lombok.Data;

@Data
public class AiFaceResponse {
    private Float similarityScore;
    private Boolean isMatch;
}