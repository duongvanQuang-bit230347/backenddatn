package com.cmc.ekyc.controller;

import com.cmc.ekyc.common.ApiResponse;
import com.cmc.ekyc.entity.EkycHistory;
import com.cmc.ekyc.repository.EkycHistoryRepository;
import com.cmc.ekyc.service.ExcelExportService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.io.ByteArrayInputStream;
import java.util.List;

@RestController
@RequestMapping("/api/v1/history")
@CrossOrigin(origins = "*")
public class HistoryController {

    private final EkycHistoryRepository historyRepository;
    private final ExcelExportService excelExportService;

    public HistoryController(EkycHistoryRepository historyRepository, ExcelExportService excelExportService) {
        this.historyRepository = historyRepository;
        this.excelExportService = excelExportService;
    }

    // 1. Tải danh sách lịch sử xác thực eKYC (Màn hình UI Lịch sử)
    @GetMapping
    public ResponseEntity<ApiResponse<List<EkycHistory>>> getEkycHistoryLog() {
        // Lấy toàn bộ lịch sử từ cơ sở dữ liệu
        List<EkycHistory> logList = historyRepository.findAll();

        return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Tải toàn bộ dữ liệu nhật ký lịch sử xác thực eKYC thành công",
                logList
        ));
    }

    // 2. Endpoint xuất file Excel báo cáo danh sách hồ sơ khách hàng
    @GetMapping("/export-excel")
    public ResponseEntity<InputStreamResource> downloadExcelReport() {
        ByteArrayInputStream in = excelExportService.exportCustomersToExcel();

        // Thiết lập cấu trúc Headers để trình duyệt hiểu đây là một file tải xuống (.xlsx)
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=danh_sach_khach_hang_ekyc.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(new InputStreamResource(in));
    }
    @GetMapping("/export-csv")
    public ResponseEntity<InputStreamResource> downloadCsvReport() {
        java.io.ByteArrayInputStream in = excelExportService.exportCustomersToCsv();

        HttpHeaders headers = new HttpHeaders();
        // Định nghĩa tên file mặc định khi trình duyệt hoặc Frontend tải về
        headers.add("Content-Disposition", "attachment; filename=danh_sach_khach_hang_ekyc.csv");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(new InputStreamResource(in));
    }
}