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

        // 1. Gọi AI OCR từ FastAPI qua AiClient
        AiOcrResponse aiResponse = aiClient.callOcrService(file);

        // 2. Validate số CCCD
        cccdValidator.validate(aiResponse.getIdNumber());

        // 3. Lấy ngày hết hạn (dateOfExpiry) và validate
        String expiry = aiResponse.getDateOfExpiry() != null ? aiResponse.getDateOfExpiry() : "";
        cccdValidator.validateExpiryDate(expiry);

        // 4. Map toàn bộ sang CccdInformation Entity
        return CccdInformation.builder()
                .cccdNumber(aiResponse.getIdNumber())
                .fullName(aiResponse.getFullName() != null
                        ? aiResponse.getFullName().toUpperCase()
                        : "")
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
            CccdInformation validatedCccd =
                    mapper.readValue(cccdDataJson, CccdInformation.class);

            cccdValidator.validate(validatedCccd.getCccdNumber());

            // Gọi AI Face Verification
            AiFaceResponse faceResponse =
                    aiClient.callFaceVerification(cccdImage, selfieImage);

            // Lưu ảnh
            String cccdPath = fileUtil.saveFile(cccdImage, "cccd");
            String selfiePath = fileUtil.saveFile(selfieImage, "selfie");

            // Lấy nhân viên đang thao tác
            User operator = userRepository.findByUsername(currentUsername)
                    .orElseThrow(() ->
                            new BusinessException("Tài khoản nhân viên vận hành phiên eKYC không tồn tại."));

            // Lưu thông tin CCCD
            validatedCccd.setFrontImageUrl(cccdPath);

            Customer customer = Customer.builder()
                    .creator(operator)
                    .fullName(validatedCccd.getFullName())
                    .cccdInformation(validatedCccd)
                    .build();

            Customer savedCustomer = customerRepository.save(customer);

            // Lưu lịch sử eKYC
            EkycHistory history = EkycHistory.builder()
                    .customer(savedCustomer)
                    .faceImageUrl(selfiePath)
                    .similarityScore(faceResponse.getSimilarityScore())
                    .threshold(0.60f)
                    .result(faceResponse.getIsMatch()
                            ? VerificationStatus.MATCHED
                            : VerificationStatus.NOT_MATCHED)
                    .build();

            return historyRepository.save(history);

        } catch (Exception e) {
            throw new BusinessException(
                    "Quy trình lưu hồ sơ định danh eKYC thất bại: " + e.getMessage());
        }
    }
}