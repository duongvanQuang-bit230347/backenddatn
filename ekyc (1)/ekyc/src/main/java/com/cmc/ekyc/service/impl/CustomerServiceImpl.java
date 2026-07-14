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
import com.cmc.ekyc.dto.request.RegisterRequest;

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
    // THÊM ĐOẠN CODE NÀY VÀO:
    @Override
    public CustomerResponse createCustomer(RegisterRequest request) {
        // 1. Tạo một thực thể Customer mới
        Customer customer = new Customer();

        // 2. Gán dữ liệu từ request sang entity
        // (Lưu ý: Bạn hãy tự điều chỉnh tên các hàm get/set cho khớp với code của bạn)
        customer.setFullName(request.getFullName());
        customer.setPhone(request.getPhone());
        customer.setEmail(request.getEmail());
        // Thêm các trường khác nếu có...

        // 3. Lưu vào Database
        Customer savedCustomer = customerRepository.save(customer);

        // 4. Trả về Response (Nếu bạn có dùng CustomerMapper thì hãy dùng nó)
        CustomerResponse response = new CustomerResponse();
        response.setId(savedCustomer.getId());
        response.setFullName(savedCustomer.getFullName());
        // Map thêm các trường khác...

        return response;
    }
}