package com.cmc.ekyc.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AiFaceResponse {
    @JsonProperty("is_match")
    private Boolean isMatch;

    @JsonProperty("similarity")
    private Float similarityScore; // Trùng khớp với trường "similarity" từ FastAPI

    @JsonProperty("confidence")
    private String confidence;

    @JsonProperty("message")
    private String message;
}