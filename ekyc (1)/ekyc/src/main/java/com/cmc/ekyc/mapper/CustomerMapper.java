package com.cmc.ekyc.mapper;

import com.cmc.ekyc.dto.response.CustomerResponse;
import com.cmc.ekyc.entity.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public CustomerResponse toResponse(Customer customer) {
        if (customer == null) return null;

        CustomerResponse response = new CustomerResponse();
        response.setId(customer.getId());
        response.setFullName(customer.getFullName());
        response.setPhone(customer.getPhone());
        response.setEmail(customer.getEmail());

        // Trích xuất an toàn số định danh từ bảng liên kết OnetoOne CccdInformation
        if (customer.getCccdInformation() != null) {
            response.setCccdNumber(customer.getCccdInformation().getCccdNumber());
        }

        response.setCreatedAt(customer.getCreatedAt());
        return response;
    }
}