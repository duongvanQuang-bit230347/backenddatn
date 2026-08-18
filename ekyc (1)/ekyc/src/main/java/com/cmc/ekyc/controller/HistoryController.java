package com.cmc.ekyc.controller;

import com.cmc.ekyc.common.ApiResponse;
import com.cmc.ekyc.entity.EkycHistory;
import com.cmc.ekyc.enums.VerificationStatus;
import com.cmc.ekyc.exception.ResourceNotFoundException;
import com.cmc.ekyc.repository.EkycHistoryRepository;
import com.cmc.ekyc.service.ExcelExportService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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

    // 1. Xem chi tiết lịch sử xác thực eKYC theo ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EkycHistory>> getHistoryDetail(@PathVariable("id") Long id) {
        EkycHistory history = historyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch sử xác thực với ID: " + id));

        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết lịch sử xác thực thành công", history));
    }

    // 2. Tải danh sách lịch sử xác thực eKYC (Hỗ trợ cả lấy tất cả lẫn Lọc/Tìm kiếm/Phân trang)
    @GetMapping
    public ResponseEntity<ApiResponse<Object>> getEkycHistoryLog(
            @RequestParam(required = false) VerificationStatus status,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "false") boolean paged,
            @PageableDefault(size = 10) Pageable pageable) {

        if (paged) {
            Page<EkycHistory> pageList = historyRepository.searchHistory(status, keyword, pageable);
            return ResponseEntity.ok(ApiResponse.success("Lấy danh sách lịch sử phân trang thành công", pageList));
        }

        List<EkycHistory> logList = historyRepository.findAll();
        return ResponseEntity.ok(ApiResponse.success("Tải toàn bộ dữ liệu nhật ký lịch sử xác thực eKYC thành công", logList));
    }

    // 3. Endpoint xuất file Excel báo cáo danh sách hồ sơ khách hàng
    @GetMapping("/export-excel")
    public ResponseEntity<InputStreamResource> downloadExcelReport() {
        ByteArrayInputStream in = excelExportService.exportCustomersToExcel();

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=danh_sach_khach_hang_ekyc.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(new InputStreamResource(in));
    }

    // 4. Endpoint xuất file CSV báo cáo danh sách hồ sơ khách hàng
    @GetMapping("/export-csv")
    public ResponseEntity<InputStreamResource> downloadCsvReport() {
        ByteArrayInputStream in = excelExportService.exportCustomersToCsv();

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=danh_sach_khach_hang_ekyc.csv");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(new InputStreamResource(in));
    }
}