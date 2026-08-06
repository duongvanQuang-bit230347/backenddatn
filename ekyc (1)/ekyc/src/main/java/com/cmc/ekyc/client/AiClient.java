package com.cmc.ekyc.client;

import com.cmc.ekyc.dto.response.AiOcrResponse;
import com.cmc.ekyc.dto.response.AiFaceResponse;
import com.cmc.ekyc.exception.BusinessException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Component
public class AiClient {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${ai.service.url:http://localhost:8000}")
    private String aiServiceUrl;

    public AiClient(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Gửi ảnh CCCD sang dịch vụ AI để bóc tách thông tin (OCR)
     */
    public AiOcrResponse callOcrService(MultipartFile cardImage) {
        String url = aiServiceUrl + "/ocr/cccd";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        try {
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

            HttpHeaders fileHeaders = new HttpHeaders();
            String contentType = cardImage.getContentType();
            fileHeaders.setContentType(MediaType.parseMediaType(contentType != null ? contentType : "image/jpeg"));

            ByteArrayResource fileAsResource = new ByteArrayResource(cardImage.getBytes()) {
                @Override
                public String getFilename() {
                    return cardImage.getOriginalFilename();
                }
            };

            HttpEntity<ByteArrayResource> fileEntity = new HttpEntity<>(fileAsResource, fileHeaders);
            body.add("file", fileEntity);

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(url, requestEntity, String.class);

            JsonNode rootNode = objectMapper.readTree(response.getBody());
            JsonNode dataNode = rootNode.get("data");

            if (dataNode == null || dataNode.isNull()) {
                throw new BusinessException("AI Service không trả về dữ liệu kết quả phân tích CCCD.");
            }

            // ĐÃ SỬA: Đi sâu thêm 1 tầng để lấy đối tượng "cccdData" từ FastAPI
            JsonNode cccdDataNode = dataNode.get("cccdData");
            if (cccdDataNode == null || cccdDataNode.isNull()) {
                throw new BusinessException("Không tìm thấy cấu trúc dữ liệu cccdData từ phản hồi AI.");
            }

            // Ánh xạ trực tiếp cccdDataNode vào Object AiOcrResponse
            return objectMapper.treeToValue(cccdDataNode, AiOcrResponse.class);

        } catch (IOException e) {
            throw new BusinessException("Lỗi đọc dữ liệu tệp tin hình ảnh CCCD: " + e.getMessage());
        } catch (Exception e) {
            throw new BusinessException("Kết nối tới AI Service (OCR) thất bại: " + e.getMessage());
        }
    }

    /**
     * Gửi ảnh chân dung và ảnh CCCD sang dịch vụ đối sánh khuôn mặt (Face Verification)
     */
    public AiFaceResponse callFaceVerification(MultipartFile cccdImage, MultipartFile selfieImage) {
        String url = aiServiceUrl + "/api/v1/ai/face-verify";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        try {
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

            HttpHeaders cccdHeaders = new HttpHeaders();
            String cccdContentType = cccdImage.getContentType();
            cccdHeaders.setContentType(MediaType.parseMediaType(cccdContentType != null ? cccdContentType : "image/jpeg"));

            ByteArrayResource cccdResource = new ByteArrayResource(cccdImage.getBytes()) {
                @Override
                public String getFilename() {
                    return cccdImage.getOriginalFilename();
                }
            };
            HttpEntity<ByteArrayResource> cccdEntity = new HttpEntity<>(cccdResource, cccdHeaders);
            body.add("cccd_image", cccdEntity);

            HttpHeaders selfieHeaders = new HttpHeaders();
            String selfieContentType = selfieImage.getContentType();
            selfieHeaders.setContentType(MediaType.parseMediaType(selfieContentType != null ? selfieContentType : "image/jpeg"));

            ByteArrayResource selfieResource = new ByteArrayResource(selfieImage.getBytes()) {
                @Override
                public String getFilename() {
                    return selfieImage.getOriginalFilename();
                }
            };
            HttpEntity<ByteArrayResource> selfieEntity = new HttpEntity<>(selfieResource, selfieHeaders);
            body.add("selfie_image", selfieEntity);

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(url, requestEntity, String.class);

            JsonNode rootNode = objectMapper.readTree(response.getBody());
            JsonNode dataNode = rootNode.get("data");

            if (dataNode == null || dataNode.isNull()) {
                throw new BusinessException("AI Service không trả về kết quả đối sánh khuôn mặt.");
            }

            return objectMapper.treeToValue(dataNode, AiFaceResponse.class);

        } catch (IOException e) {
            throw new BusinessException("Lỗi đọc dữ liệu hình ảnh đối sánh: " + e.getMessage());
        } catch (Exception e) {
            throw new BusinessException("Truyền tải tệp tin đối sánh khuôn mặt sang AI Service thất bại: " + e.getMessage());
        }
    }
}