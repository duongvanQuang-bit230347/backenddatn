package com.cmc.ekyc.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AiFaceResponse {
    private Float similarityScore;
    private Boolean isMatch;
}