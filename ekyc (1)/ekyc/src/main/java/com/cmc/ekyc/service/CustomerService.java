package com.cmc.ekyc.service;

import com.cmc.ekyc.dto.response.CustomerResponse;
import com.cmc.ekyc.entity.Customer;
import java.util.List;

public interface CustomerService {
    List<CustomerResponse> getAllCustomers();
    List<CustomerResponse> searchCustomers(String keyword);
    Customer getCustomerById(Long id); // Xem chi tiết hồ sơ đầy đủ ảnh
    void deleteCustomer(Long id);
}