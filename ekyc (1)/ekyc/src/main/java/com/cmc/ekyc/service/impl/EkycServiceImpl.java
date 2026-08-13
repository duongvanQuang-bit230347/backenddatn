package com.cmc.ekyc.service.impl;

import com.cmc.ekyc.client.AiClient;
import com.cmc.ekyc.dto.response.AiFaceResponse;
import com.cmc.ekyc.dto.response.AiOcrResponse;
import com.cmc.ekyc.entity.*;
import com.cmc.ekyc.enums.VerificationStatus;
import com.cmc.ekyc.exception.BusinessException;
import com.cmc.ekyc.exception.ResourceNotFoundException;
import com.cmc.ekyc.repository.*;
import com.cmc.ekyc.service.EkycService;
import com.cmc.ekyc.util.FileUtil;
import com.cmc.ekyc.validator.CCCDValidator;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class EkycServiceImpl implements EkycService {

    private final AiClient aiClient;
    private final CccdInformationRepository cccdInformationRepository;
    private final CCCDValidator cccdValidator;
    private final CustomerRepository customerRepository;
    private final EkycHistoryRepository historyRepository;
    private final UserRepository userRepository;
    private final FileUtil fileUtil;

    public EkycServiceImpl(AiClient aiClient,
                           CccdInformationRepository cccdInformationRepository,
                           CCCDValidator cccdValidator,
                           CustomerRepository customerRepository,
                           EkycHistoryRepository historyRepository,
                           UserRepository userRepository,
                           FileUtil fileUtil) {
        this.aiClient = aiClient;
        this.cccdInformationRepository = cccdInformationRepository;
        this.cccdValidator = cccdValidator;
        this.customerRepository = customerRepository;
        this.historyRepository = historyRepository;
        this.userRepository = userRepository;
        this.fileUtil = fileUtil;
    }

    @Override
    @Transactional
    public CccdInformation processCccdOcr(MultipartFile file) {
        // 1. Gọi AI OCR từ FastAPI
        AiOcrResponse aiResponse = aiClient.callOcrService(file);

        // 2. Validate dữ liệu OCR
        cccdValidator.validate(aiResponse.getIdNumber());
        String expiry = aiResponse.getDateOfExpiry() != null ? aiResponse.getDateOfExpiry() : "";
        cccdValidator.validateExpiryDate(expiry);

        // 3. Map sang Entity
        return CccdInformation.builder()
                .cccdNumber(aiResponse.getIdNumber())
                .fullName(aiResponse.getFullName() != null ? aiResponse.getFullName().toUpperCase() : "")
                .dateOfBirth(aiResponse.getDateOfBirth())
                .gender(aiResponse.getGender())
                .nationality(aiResponse.getNationality())
                .placeOfOrigin(aiResponse.getPlaceOfOrigin())
                .placeOfResidence(aiResponse.getPlaceOfResidence())
                .expiryDate(expiry)
                .build();
    }

    @Override
    @Transactional
    public EkycHistory verifyFaceAndSaveCustomer(
            Long customerId, // Thêm ID khách hàng đã tạo ở Bước 1
            MultipartFile cccdImage,
            MultipartFile selfieImage,
            String cccdDataJson,
            String currentUsername) {

        try {
            ObjectMapper mapper = new ObjectMapper();

            if (cccdDataJson != null && cccdDataJson.startsWith("\"") && cccdDataJson.endsWith("\"")) {
                cccdDataJson = mapper.readValue(cccdDataJson, String.class);
            }

            CccdInformation validatedCccd = mapper.readValue(cccdDataJson, CccdInformation.class);
            cccdValidator.validate(validatedCccd.getCccdNumber());

            // -----------------------------------------------------------------------------
            // YÊU CẦU 1: KIỂM TRA SỐ CCCD ĐÃ TỒN TẠI TRONG DATABASE CHƯA
            // -----------------------------------------------------------------------------
            boolean isCccdExist = cccdInformationRepository.findByCccdNumber(validatedCccd.getCccdNumber()).isPresent();
            if (isCccdExist) {
                throw new BusinessException("Tài khoản với số CCCD [" + validatedCccd.getCccdNumber() + "] đã tồn tại trong hệ thống.");
            }

            // -----------------------------------------------------------------------------
            // YÊU CẦU 2: GỌI AI ĐỐI SÁNH KHUÔN MẶT VÀ KIỂM TRA MỨC ĐỘ TRÙNG KHỚP
            // -----------------------------------------------------------------------------
            AiFaceResponse faceResponse = aiClient.callFaceVerification(cccdImage, selfieImage);

            // Nếu AI trả về result = false (NOT_MATCHED) hoặc null -> Báo lỗi và dừng ngay (không lưu DB/File)
            if (faceResponse == null || !Boolean.TRUE.equals(faceResponse.getIsMatch())) {
                throw new BusinessException("Xác thực khuôn mặt thất bại: Khuôn mặt không trùng khớp với ảnh CCCD (NOT_MATCHED). Hồ sơ không được lưu!");
            }

            // -----------------------------------------------------------------------------
            // KHI ĐÃ MATCHED VÀ CCCD CHƯA TỒN TẠI -> TIẾN HÀNH LƯU FILE VÀ CẬP NHẬT DATABASE
            // -----------------------------------------------------------------------------

            // 1. Lưu tệp ảnh vào đĩa cứng/storage
            String cccdPath = fileUtil.saveFile(cccdImage, "cccd");
            String selfiePath = fileUtil.saveFile(selfieImage, "selfie");

            // 2. Lấy thông tin khách hàng đã khởi tạo tạm thời ở Bước 1
            Customer customer = customerRepository.findById(customerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin khách hàng tạm thời với ID: " + customerId));

            // 3. Lấy nhân viên thao tác
            User operator = userRepository.findByUsername(currentUsername)
                    .orElse(null);

            // 4. Lưu bản ghi CccdInformation chính thức
            validatedCccd.setFrontImageUrl(cccdPath);
            CccdInformation savedCccd = cccdInformationRepository.save(validatedCccd);

            // 5. CẬP NHẬT NỐI cccd_id VÀO CUSTOMER ĐÃ CÓ BƯỚC 1 (Giữ nguyên Email, SĐT, Note)
            customer.setCccdInformation(savedCccd);
            if (operator != null) {
                customer.setCreator(operator);
            }
            if (savedCccd.getFullName() != null && !savedCccd.getFullName().isBlank()) {
                customer.setFullName(savedCccd.getFullName()); // Cập nhật lại tên chuẩn theo CCCD
            }

            Customer updatedCustomer = customerRepository.save(customer);

            // 6. Lưu Lịch sử eKYC
            EkycHistory history = EkycHistory.builder()
                    .customer(updatedCustomer)
                    .faceImageUrl(selfiePath)
                    .similarityScore(faceResponse.getSimilarityScore())
                    .threshold(0.60f)
                    .result(VerificationStatus.MATCHED)
                    .build();

            return historyRepository.save(history);

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("Quy trình lưu hồ sơ định danh eKYC thất bại: " + e.getMessage());
        }
    }
}