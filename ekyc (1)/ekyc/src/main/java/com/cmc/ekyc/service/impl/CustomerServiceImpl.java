package com.cmc.ekyc.service.impl;

import com.cmc.ekyc.dto.request.CustomerUpdateRequest;
import com.cmc.ekyc.dto.response.CustomerResponse;
import com.cmc.ekyc.entity.*;
import com.cmc.ekyc.enums.VerificationStatus;
import com.cmc.ekyc.exception.BusinessException;
import com.cmc.ekyc.exception.ResourceNotFoundException;
import com.cmc.ekyc.mapper.CustomerMapper;
import com.cmc.ekyc.repository.*;
import com.cmc.ekyc.service.CustomerService;
import com.cmc.ekyc.util.FileUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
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

    // ĐÃ THÊM: Các Repository và Util cần thiết để lưu toàn bộ hồ sơ
    private final CccdInformationRepository cccdInformationRepository;
    private final EkycHistoryRepository historyRepository;
    private final UserRepository userRepository;
    private final FileUtil fileUtil;

    public CustomerServiceImpl(CustomerRepository customerRepository,
                               CustomerMapper customerMapper,
                               CccdInformationRepository cccdInformationRepository,
                               EkycHistoryRepository historyRepository,
                               UserRepository userRepository,
                               FileUtil fileUtil) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
        this.cccdInformationRepository = cccdInformationRepository;
        this.historyRepository = historyRepository;
        this.userRepository = userRepository;
        this.fileUtil = fileUtil;
    }

    @Override
    @Transactional
    public CustomerResponse createCustomer(String fullName, String phone, String email, String note, MultipartFile fileFront) {
        Customer customer = new Customer();
        customer.setFullName(fullName);
        customer.setPhone(phone);
        customer.setEmail(email);
        customer.setCreatedAt(LocalDateTime.now());

        Customer savedCustomer = customerRepository.save(customer);
        return customerMapper.toResponse(savedCustomer);
    }

    // =========================================================================
    // ĐÃ THÊM: HÀM LƯU TỔNG HỢP (GỌI TỪ BƯỚC 7)
    // =========================================================================
    @Override
    @Transactional
    public CustomerResponse registerFullCustomer(
            String fullName, String phone, String email,
            MultipartFile fileFront, MultipartFile fileSelfie,
            String cccdDataJson, Float similarityScore, String currentUsername) {

        try {
            ObjectMapper mapper = new ObjectMapper();
            if (cccdDataJson != null && cccdDataJson.startsWith("\"") && cccdDataJson.endsWith("\"")) {
                cccdDataJson = mapper.readValue(cccdDataJson, String.class);
            }

            CccdInformation validatedCccd = mapper.readValue(cccdDataJson, CccdInformation.class);

            // 1. Kiểm tra CCCD trùng lặp
            boolean isCccdExist = cccdInformationRepository.findByCccdNumber(validatedCccd.getCccdNumber()).isPresent();
            if (isCccdExist) {
                throw new BusinessException("Căn cước công dân [" + validatedCccd.getCccdNumber() + "] đã được đăng ký trong hệ thống. Vui lòng sử dụng giấy tờ khác.");
            }

            // 2. Lưu file vật lý
            String cccdPath = fileUtil.saveFile(fileFront, "cccd");
            String selfiePath = fileUtil.saveFile(fileSelfie, "selfie");

            // 3. Lưu bảng CccdInformation
            validatedCccd.setFrontImageUrl(cccdPath);
            CccdInformation savedCccd = cccdInformationRepository.save(validatedCccd);

            // 4. Lấy thông tin User thao tác
            User operator = null;
            if (currentUsername != null) {
                operator = userRepository.findByUsername(currentUsername).orElse(null);
            }

            // 5. Tạo và lưu Customer
            Customer customer = new Customer();
            // Lấy tên từ CCCD làm chuẩn, nếu OCR không có thì lấy tên nhập từ form
            customer.setFullName(savedCccd.getFullName() != null && !savedCccd.getFullName().isBlank() ? savedCccd.getFullName() : fullName);
            customer.setPhone(phone);
            customer.setEmail(email);
            customer.setCreatedAt(LocalDateTime.now());
            customer.setCccdInformation(savedCccd);
            if (operator != null) {
                customer.setCreator(operator);
            }
            Customer savedCustomer = customerRepository.save(customer);

            // 6. Lưu EkycHistory
            EkycHistory history = EkycHistory.builder()
                    .customer(savedCustomer)
                    .faceImageUrl(selfiePath)
                    .similarityScore(similarityScore)
                    .threshold(0.60f)
                    .result(similarityScore >= 80.0f ? VerificationStatus.MATCHED : VerificationStatus.NOT_MATCHED)
                    .build();
            historyRepository.save(history);

            return customerMapper.toResponse(savedCustomer);

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("Lỗi hệ thống khi lưu hồ sơ: " + e.getMessage());
        }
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