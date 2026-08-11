package com.cmc.ekyc.service.impl;

import com.cmc.ekyc.client.AiClient;
import com.cmc.ekyc.dto.response.AiFaceResponse;
import com.cmc.ekyc.dto.response.AiOcrResponse;
import com.cmc.ekyc.entity.*;
import com.cmc.ekyc.enums.VerificationStatus;
import com.cmc.ekyc.exception.BusinessException;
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
            // KHI ĐÃ MATCHED VÀ CCCD CHƯA TỒN TẠI -> TIẾN HÀNH LƯU FILE VÀ DATABASE
            // -----------------------------------------------------------------------------

            // 1. Lưu tệp ảnh vào đĩa cứng/storage
            String cccdPath = fileUtil.saveFile(cccdImage, "cccd");
            String selfiePath = fileUtil.saveFile(selfieImage, "selfie");

            // 2. Lấy nhân viên thao tác
            User operator = userRepository.findByUsername(currentUsername)
                    .orElseThrow(() -> new BusinessException("Tài khoản nhân viên vận hành không tồn tại."));

            // 3. Lưu bản ghi CccdInformation
            validatedCccd.setFrontImageUrl(cccdPath);
            CccdInformation savedCccd = cccdInformationRepository.save(validatedCccd);

            // 4. Tạo mới Khách hàng (Customer)
            Customer customer = Customer.builder()
                    .creator(operator)
                    .fullName(savedCccd.getFullName())
                    .cccdInformation(savedCccd)
                    .build();

            Customer savedCustomer = customerRepository.save(customer);

            // 5. Lưu Lịch sử eKYC
            EkycHistory history = EkycHistory.builder()
                    .customer(savedCustomer)
                    .faceImageUrl(selfiePath)
                    .similarityScore(faceResponse.getSimilarityScore())
                    .threshold(0.60f)
                    .result(VerificationStatus.MATCHED)
                    .build();

            return historyRepository.save(history);

        } catch (BusinessException e) {
            // Giữ nguyên thông báo lỗi nghiệp vụ để trả về cho Client/Postman
            throw e;
        } catch (Exception e) {
            throw new BusinessException("Quy trình lưu hồ sơ định danh eKYC thất bại: " + e.getMessage());
        }
    }
}