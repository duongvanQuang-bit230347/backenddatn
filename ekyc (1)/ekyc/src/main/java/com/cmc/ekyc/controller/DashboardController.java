package com.cmc.ekyc.controller;

import com.cmc.ekyc.common.ApiResponse;
import com.cmc.ekyc.dto.response.DashboardStatsResponse;
import com.cmc.ekyc.enums.VerificationStatus;
import com.cmc.ekyc.repository.CustomerRepository;
import com.cmc.ekyc.repository.EkycHistoryRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    private final CustomerRepository customerRepository;
    private final EkycHistoryRepository historyRepository;

    public DashboardController(CustomerRepository customerRepository, EkycHistoryRepository historyRepository) {
        this.customerRepository = customerRepository;
        this.historyRepository = historyRepository;
    }

    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboardStatistics() {
        // 1. Đếm tổng số khách hàng trong hệ thống
        long totalCustomers = customerRepository.count();

        // 2. Đếm tổng số lượt quét/gọi eKYC lịch sử
        long totalVerifications = historyRepository.count();

        // 3. Đếm số lượt trùng khớp (MATCHED)
        long successfulMatches = historyRepository.findAll().stream()
                .filter(h -> h.getResult() == VerificationStatus.MATCHED)
                .count();

        // 4. Đếm số lượt không trùng khớp (NOT_MATCHED)
        long failedMatches = historyRepository.findAll().stream()
                .filter(h -> h.getResult() == VerificationStatus.NOT_MATCHED)
                .count();

        // Đóng gói dữ liệu vào DTO
        DashboardStatsResponse stats = DashboardStatsResponse.builder()
                .totalCustomers(totalCustomers)
                .totalVerifications(totalVerifications)
                .successfulMatches(successfulMatches)
                .failedMatches(failedMatches)
                .build();

        return ResponseEntity.ok(new ApiResponse<>(true, "Tải số liệu báo cáo Dashboard thành công", stats));
    }
}