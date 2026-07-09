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

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    public CustomerServiceImpl(CustomerRepository customerRepository,
                               CustomerMapper customerMapper) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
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
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không thể xóa. Không tìm thấy khách hàng ID: " + id));

        customerRepository.delete(customer);
    }

    @Override
    @Transactional
    public CustomerResponse updateCustomer(Long id, CustomerUpdateRequest request) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy hồ sơ khách hàng ID: " + id));

        // Cập nhật thông tin Customer
        customer.setFullName(request.getFullName());
        customer.setPhone(request.getPhone());
        customer.setEmail(request.getEmail());

        // Cập nhật thông tin CCCD (nếu có)
        CccdInformation cccd = customer.getCccdInformation();

        if (cccd != null) {
            cccd.setCccdNumber(request.getCccdNumber());
            cccd.setFullName(
                    request.getFullName() != null
                            ? request.getFullName().toUpperCase()
                            : null
            );
            cccd.setDateOfBirth(request.getDateOfBirth());
            cccd.setGender(request.getGender());
            cccd.setNationality(request.getNationality());
            cccd.setPlaceOfOrigin(request.getPlaceOfOrigin());
            cccd.setPlaceOfResidence(request.getPlaceOfResidence());
        }

        Customer updatedCustomer = customerRepository.save(customer);

        return customerMapper.toResponse(updatedCustomer);
    }
}