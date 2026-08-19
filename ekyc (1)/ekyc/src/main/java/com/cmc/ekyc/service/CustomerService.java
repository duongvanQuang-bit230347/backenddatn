package com.cmc.ekyc.service;

import com.cmc.ekyc.dto.request.CustomerUpdateRequest;
import com.cmc.ekyc.dto.response.CustomerResponse;
import com.cmc.ekyc.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface CustomerService {

    // API Đăng ký khách hàng Bước 1 (Chỉ nhận duy nhất 1 ảnh mặt trước tùy chọn)
    CustomerResponse createCustomer(
            String fullName,
            String phone,
            String email,
            String note,
            MultipartFile fileFront
    );

    CustomerResponse updateCustomer(Long id, CustomerUpdateRequest request);
    Customer getCustomerById(Long id);
    List<CustomerResponse> getAllCustomers();
    List<CustomerResponse> searchCustomers(String keyword);
    void deleteCustomer(Long id);
    CustomerResponse registerFullCustomer(String fullName, String phone, String email, MultipartFile fileFront, MultipartFile fileSelfie, String cccdDataJson, Float similarityScore, String currentUsername);
}