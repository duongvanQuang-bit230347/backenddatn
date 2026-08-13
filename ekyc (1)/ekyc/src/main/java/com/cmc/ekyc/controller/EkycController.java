package com.cmc.ekyc.controller;

import com.cmc.ekyc.common.ApiResponse;
import com.cmc.ekyc.entity.CccdInformation;
import com.cmc.ekyc.entity.EkycHistory;
import com.cmc.ekyc.service.EkycService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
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

    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<EkycHistory>> verifyCustomerFace(
            @RequestParam("customer_id") Long customerId, // Nhận customer_id đã tạo tạm ở Bước 1
            @RequestParam("cccd_image") MultipartFile cccdImage,
            @RequestParam("selfie_image") MultipartFile selfieImage,
            @RequestParam("cccd_data_json") String cccdDataJson) {

        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();

        // Truyền customerId vào làm tham số đầu tiên
        EkycHistory executionReport = ekycService.verifyFaceAndSaveCustomer(
                customerId, cccdImage, selfieImage, cccdDataJson, currentUsername);

        ApiResponse<EkycHistory> apiResponse = ApiResponse.<EkycHistory>builder()
                .success(true)
                .message("Xác thực sinh trắc học khuôn mặt và lưu hồ sơ khách hàng thành công")
                .data(executionReport)
                .build();

        return ResponseEntity.ok(apiResponse);
    }
}