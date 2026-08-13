package com.cmc.ekyc.service.impl;

import com.cmc.ekyc.dto.request.CustomerUpdateRequest;
import com.cmc.ekyc.dto.response.CustomerResponse;
import com.cmc.ekyc.entity.CccdInformation;
import com.cmc.ekyc.entity.Customer;
import com.cmc.ekyc.exception.BusinessException;
import com.cmc.ekyc.exception.ResourceNotFoundException;
import com.cmc.ekyc.mapper.CustomerMapper;
import com.cmc.ekyc.repository.CccdInformationRepository;
import com.cmc.ekyc.repository.CustomerRepository;
import com.cmc.ekyc.service.CustomerService;
import com.cmc.ekyc.util.FileUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CccdInformationRepository cccdInformationRepository;
    private final CustomerMapper customerMapper;
    private final FileUtil fileUtil;

    public CustomerServiceImpl(CustomerRepository customerRepository,
                               CccdInformationRepository cccdInformationRepository,
                               CustomerMapper customerMapper,
                               FileUtil fileUtil) {
        this.customerRepository = customerRepository;
        this.cccdInformationRepository = cccdInformationRepository;
        this.customerMapper = customerMapper;
        this.fileUtil = fileUtil;
    }

    @Override
    @Transactional
    public CustomerResponse createCustomer(
            String fullName,
            String phone,
            String email,
            String note,
            MultipartFile fileFront) {

        Customer customer = new Customer();
        customer.setFullName(fullName);
        customer.setPhone(phone);
        customer.setEmail(email);
        customer.setCreatedAt(LocalDateTime.now());

        Customer savedCustomer = customerRepository.save(customer);

        if (fileFront != null && !fileFront.isEmpty()) {
            try {
                // Xử lý IOException từ fileUtil
                String frontUrl = fileUtil.saveFile(fileFront, "uploads/cccd");

                CccdInformation cccd = new CccdInformation();
                cccd.setFrontImageUrl(frontUrl);
                cccd.setCccdNumber("TEMP_" + UUID.randomUUID().toString().substring(0, 7));
                cccd.setFullName(fullName != null ? fullName.toUpperCase() : "CHƯA XÁC THỰC");

                CccdInformation savedCccd = cccdInformationRepository.save(cccd);

                savedCustomer.setCccdInformation(savedCccd);
                savedCustomer = customerRepository.save(savedCustomer);
            } catch (Exception e) {
                throw new BusinessException("Lỗi khi lưu tệp ảnh CCCD: " + e.getMessage());
            }
        }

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

        customer.setFullName(request.getFullName());
        customer.setPhone(request.getPhone());
        customer.setEmail(request.getEmail());

        CccdInformation cccd = customer.getCccdInformation();
        if (cccd != null) {
            cccd.setCccdNumber(request.getCccdNumber());
            cccd.setFullName(request.getFullName() != null ? request.getFullName().toUpperCase() : null);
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