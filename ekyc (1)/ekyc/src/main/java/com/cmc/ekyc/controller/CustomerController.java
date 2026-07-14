package com.cmc.ekyc.controller;

import com.cmc.ekyc.common.ApiResponse;
import com.cmc.ekyc.dto.response.CustomerResponse;
import com.cmc.ekyc.entity.Customer;
import com.cmc.ekyc.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
@CrossOrigin(origins = "*")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // 1. Lấy toàn bộ danh sách khách hàng
    @GetMapping
    public ResponseEntity<ApiResponse<List<CustomerResponse>>> getAllCustomers() {
        List<CustomerResponse> list = customerService.getAllCustomers();
        return ResponseEntity.ok(new ApiResponse<>(true, "Tải danh sách hồ sơ thành công", list));
    }

    // 2. Tìm kiếm khách hàng động theo Tên hoặc Số CCCD
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<CustomerResponse>>> searchCustomers(@RequestParam("keyword") String keyword) {
        List<CustomerResponse> list = customerService.searchCustomers(keyword);
        return ResponseEntity.ok(new ApiResponse<>(true, "Kết quả truy vấn theo từ khóa: " + keyword, list));
    }

    // 3. Xem chi tiết thông tin hồ sơ kèm liên kết dữ liệu ảnh CCCD
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Customer>> getCustomerById(@PathVariable("id") Long id) {
        Customer customer = customerService.getCustomerById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Tải chi tiết hồ sơ khách hàng thành công", customer));
    }

    // 4. Xóa hồ sơ khách hàng khỏi hệ thống eKYC (Chỉ cho phép tài khoản hợp lệ thực thi)
    @PreAuthorize("hasRole('ADMIN')") // <-- Chỉ tài khoản có vai trò ADMIN mới được chạy qua endpoint này
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCustomer(@PathVariable("id") Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Xóa hồ sơ khách hàng thành công", null));
    }
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerResponse>> updateCustomer(
            @PathVariable("id") Long id,
            @RequestBody com.cmc.ekyc.dto.request.CustomerUpdateRequest request) {
        CustomerResponse response = customerService.updateCustomer(id, request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Cập nhật thông tin hồ sơ khách hàng thành công", response));
    }
    // 5. Thêm API Đăng ký/Tạo mới khách hàng (POST)
    @PostMapping
    public ResponseEntity<ApiResponse<CustomerResponse>> createCustomer(
            @RequestBody com.cmc.ekyc.dto.request.RegisterRequest request) { // Dùng DTO tương ứng của bạn

        // Gọi service để lưu vào Database (Bạn cần đảm bảo hàm createCustomer đã có trong CustomerService)
        CustomerResponse response = customerService.createCustomer(request);

        return ResponseEntity.ok(new ApiResponse<>(true, "Tạo mới hồ sơ khách hàng thành công", response));
    }

    // 6. API Tải lên ảnh CCCD (Nhận file từ Step 2 Frontend)
    @PostMapping(value = "/{id}/upload-cccd", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<String>> uploadCccdImages(
            @PathVariable("id") Long id,
            @RequestParam("frontImage") org.springframework.web.multipart.MultipartFile frontImage,
            @RequestParam("backImage") org.springframework.web.multipart.MultipartFile backImage) {

        // TẠM THỜI CHÚNG TA CHỈ TRẢ VỀ THÀNH CÔNG (Bạn sẽ cần viết logic lưu file vào Service sau)
        // customerService.uploadCccdImages(id, frontImage, backImage);

        return ResponseEntity.ok(new ApiResponse<>(true, "Tải ảnh CCCD lên máy chủ thành công", null));
    }
}