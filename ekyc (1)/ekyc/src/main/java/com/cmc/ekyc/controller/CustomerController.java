package com.cmc.ekyc.controller;

import com.cmc.ekyc.common.ApiResponse;
import com.cmc.ekyc.dto.response.CustomerResponse;
import com.cmc.ekyc.entity.Customer;
import com.cmc.ekyc.service.CustomerService;
import org.springframework.http.ResponseEntity;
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
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCustomer(@PathVariable("id") Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Đã loại bỏ hồ sơ khách hàng mang ID " + id + " ra khỏi cơ sở dữ liệu", null));
    }
}