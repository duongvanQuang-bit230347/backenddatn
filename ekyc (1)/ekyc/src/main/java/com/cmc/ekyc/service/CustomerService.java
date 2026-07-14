package com.cmc.ekyc.service;

import com.cmc.ekyc.dto.response.CustomerResponse;
import com.cmc.ekyc.entity.Customer;
import java.util.List;
import com.cmc.ekyc.dto.request.RegisterRequest;

public interface CustomerService {
    List<CustomerResponse> getAllCustomers();
    List<CustomerResponse> searchCustomers(String keyword);
    Customer getCustomerById(Long id); // Xem chi tiết hồ sơ đầy đủ ảnh
    void deleteCustomer(Long id);
    // Thêm dòng này vào cuối file CustomerService.java (trước dấu đóng ngoặc vạn)
    CustomerResponse createCustomer(RegisterRequest request);
    com.cmc.ekyc.dto.response.CustomerResponse updateCustomer(Long id, com.cmc.ekyc.dto.request.CustomerUpdateRequest request);

}