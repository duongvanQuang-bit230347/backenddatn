package com.cmc.ekyc.controller;

import com.cmc.ekyc.common.ApiResponse;
import com.cmc.ekyc.dto.request.CustomerUpdateRequest;
import com.cmc.ekyc.dto.response.CustomerResponse;
import com.cmc.ekyc.entity.Customer;
import com.cmc.ekyc.service.CustomerService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
@CrossOrigin(origins = "*")
@Validated
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<CustomerResponse> createCustomer(
            @RequestParam("fullName") @NotBlank(message = "Họ và tên không được để trống") String fullName,
            @RequestParam("phone") @NotBlank(message = "Số điện thoại không được để trống") @Pattern(regexp = "^0\\d{9}$", message = "Số điện thoại bắt buộc phải gồm đúng 10 chữ số và bắt đầu bằng số 0 (Ví dụ: 0912345678)") String phone,
            @RequestParam(value = "email", required = false) @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@gmail\\.com$", message = "Email bắt buộc phải có đuôi @gmail.com (Ví dụ: customer@gmail.com)") String email,
            @RequestParam(value = "note", required = false) String note,
            @RequestPart(value = "fileFront", required = false) MultipartFile fileFront) {

        CustomerResponse response = customerService.createCustomer(
                fullName, phone, email, note, fileFront);

        return ApiResponse.success("Tạo thông tin khách hàng thành công!", response);
    }

    // =========================================================================
    // ĐÃ THÊM: API CHỐT HỒ SƠ TỪ BƯỚC 7
    // =========================================================================
    @PostMapping(value = "/register-full", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<CustomerResponse> registerFullCustomer(
            @RequestParam("fullName") @NotBlank(message = "Họ và tên không được để trống") String fullName,
            @RequestParam("phone") @NotBlank(message = "Số điện thoại không được để trống") String phone,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam("fileFront") MultipartFile fileFront,
            @RequestParam("fileSelfie") MultipartFile fileSelfie,
            @RequestParam("cccdDataJson") String cccdDataJson,
            @RequestParam("similarityScore") Float similarityScore) {

        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();

        CustomerResponse response = customerService.registerFullCustomer(
                fullName, phone, email, fileFront, fileSelfie, cccdDataJson, similarityScore, currentUsername);

        return ApiResponse.success("Lưu hồ sơ định danh thành công!", response);
    }

    @GetMapping
    public ApiResponse<List<CustomerResponse>> getAllCustomers() {
        return ApiResponse.success(customerService.getAllCustomers());
    }

    @GetMapping("/search")
    public ApiResponse<List<CustomerResponse>> searchCustomers(@RequestParam String keyword) {
        return ApiResponse.success(customerService.searchCustomers(keyword));
    }

    @GetMapping("/{id}")
    public ApiResponse<Customer> getCustomerById(@PathVariable Long id) {
        return ApiResponse.success(customerService.getCustomerById(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<CustomerResponse> updateCustomer(@PathVariable Long id, @RequestBody CustomerUpdateRequest request) {
        return ApiResponse.success(customerService.updateCustomer(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ApiResponse.success("Xóa khách hàng thành công!");
    }
}