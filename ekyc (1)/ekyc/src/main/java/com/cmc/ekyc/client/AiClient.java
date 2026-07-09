package com.cmc.ekyc.client;

import com.cmc.ekyc.dto.response.AiOcrResponse;
import com.cmc.ekyc.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

@Component
public class AiClient {

    private final RestTemplate restTemplate;

    @Value("${ai.service.url:http://localhost:8000}") // Gọi sang địa chỉ nền của FastAPI [cite: 374]
    private String aiServiceUrl;

    public AiClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public AiOcrResponse callOcrService(MultipartFile cardImage) {
        String url = aiServiceUrl + "/api/v1/ai/ocr";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA); // Ép kiểu dữ liệu đa phần Multipart [cite: 367]

        try {
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", new ByteArrayResource(cardImage.getBytes()) {
                @Override
                public String getFilename() {
                    return cardImage.getOriginalFilename();
                }
            });

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
            ResponseEntity<AiOcrResponse> response = restTemplate.postForEntity(url, requestEntity, AiOcrResponse.class);
            return response.getBody();
        } catch (Exception e) {
            throw new BusinessException("Quá trình truyền tải tệp tin và kết nối tới AI Service thất bại: " + e.getMessage());
        }
    }
    public com.cmc.ekyc.dto.response.AiFaceResponse callFaceVerification(MultipartFile cccdImage, MultipartFile selfieImage) {
        String url = aiServiceUrl + "/api/v1/ai/face-verify";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        try {
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("cccd_image", new ByteArrayResource(cccdImage.getBytes()) {
                @Override public String getFilename() { return cccdImage.getOriginalFilename(); }
            });
            body.add("selfie_image", new ByteArrayResource(selfieImage.getBytes()) {
                @Override public String getFilename() { return selfieImage.getOriginalFilename(); }
            });

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            // Chỉ định tường minh class nhận phản hồi JSON
            ResponseEntity<com.cmc.ekyc.dto.response.AiFaceResponse> response =
                    restTemplate.postForEntity(url, requestEntity, com.cmc.ekyc.dto.response.AiFaceResponse.class);

            return response.getBody();
        } catch (Exception e) {
            throw new BusinessException("Truyền tải tệp tin đối sánh khuôn mặt sang AI Service thất bại: " + e.getMessage());
        }
    }
}