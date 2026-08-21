package com.cmc.ekyc.controller;

import com.cmc.ekyc.common.ApiResponse;
import com.cmc.ekyc.dto.response.AiFaceResponse;
import com.cmc.ekyc.entity.CccdInformation;
import com.cmc.ekyc.service.EkycService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/ekyc")
@CrossOrigin(origins = "*")
public class EkycController {

    private final EkycService ekycService;

    public EkycController(EkycService ekycService) {
        this.ekycService = ekycService;
    }

    @PostMapping("/ocr")
    public ResponseEntity<ApiResponse<CccdInformation>> uploadCccd(@RequestParam("file") MultipartFile file) {
        CccdInformation parsedData = ekycService.processCccdOcr(file);

        ApiResponse<CccdInformation> apiResponse = ApiResponse.<CccdInformation>builder()
                .success(true)
                .message("Xử lý nhận dạng và trích xuất thông tin OCR CCCD thành công")
                .data(parsedData)
                .build();

        return ResponseEntity.ok(apiResponse);
    }

    // ĐÃ SỬA: Chỉ nhận 2 ảnh để gọi AI, không cần customer_id, không lưu Database
    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<AiFaceResponse>> verifyCustomerFace(
            @RequestParam("cccd_image") MultipartFile cccdImage,
            @RequestParam("selfie_image") MultipartFile selfieImage,
            @RequestParam(value = "cccd_number", required = false) String cccdNumber) {

        AiFaceResponse faceResponse = ekycService.verifyFaceOnly(cccdImage, selfieImage, cccdNumber);

        ApiResponse<AiFaceResponse> apiResponse = ApiResponse.<AiFaceResponse>builder()
                .success(true)
                .message("So khớp khuôn mặt thành công")
                .data(faceResponse)
                .build();

        return ResponseEntity.ok(apiResponse);
    }
}