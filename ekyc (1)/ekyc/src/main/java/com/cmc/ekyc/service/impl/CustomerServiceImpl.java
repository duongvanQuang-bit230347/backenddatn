package com.cmc.ekyc.service.impl;

import com.cmc.ekyc.dto.request.CustomerUpdateRequest;
import com.cmc.ekyc.dto.response.CustomerResponse;
import com.cmc.ekyc.entity.CccdInformation;
import com.cmc.ekyc.entity.Customer;
import com.cmc.ekyc.exception.ResourceNotFoundException;
import com.cmc.ekyc.mapper.CustomerMapper;
import com.cmc.ekyc.repository.CustomerRepository;
import com.cmc.ekyc.service.CustomerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    public CustomerServiceImpl(CustomerRepository customerRepository, CustomerMapper customerMapper) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
    }

    // =========================================================================
    // BƯỚC 1: TẠO HỒ SƠ TẠM THỜI (LƯU EMAIL, PHONE, TÊN ĐỂ LẤY CUSTOMER ID)
    // =========================================================================
    @Override
    @Transactional
    public CustomerResponse createCustomer(String fullName, String phone, String email, String note, MultipartFile fileFront) {
        Customer customer = new Customer();
        customer.setFullName(fullName);
        customer.setPhone(phone);
        customer.setEmail(email);
        customer.setCreatedAt(LocalDateTime.now());

        // Lưu tạm Customer xuống DB -> Thu được customerId để dùng cho các bước OCR & Face-verify sau
        Customer savedCustomer = customerRepository.save(customer);

        return customerMapper.toResponse(savedCustomer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(customerMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponse> searchCustomers(String keyword) {
        return customerRepository.searchCustomers(keyword).stream()
                .map(customerMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Hồ sơ khách hàng mang định danh ID " + id + " không tồn tại trên hệ thống."));
    }

    @Override
    @Transactional
    public void deleteCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng ID: " + id));
        customerRepository.delete(customer);
    }

    @Override
    @Transactional
    public CustomerResponse updateCustomer(Long id, CustomerUpdateRequest request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ khách hàng ID: " + id));

        customer.setFullName(request.getFullName());
        customer.setPhone(request.getPhone());
        customer.setEmail(request.getEmail());

        Customer updatedCustomer = customerRepository.save(customer);
        return customerMapper.toResponse(updatedCustomer);
    }
}