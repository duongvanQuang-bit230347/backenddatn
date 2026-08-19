package com.cmc.ekyc.service.impl;

import com.cmc.ekyc.client.AiClient;
import com.cmc.ekyc.dto.response.AiFaceResponse;
import com.cmc.ekyc.dto.response.AiOcrResponse;
import com.cmc.ekyc.entity.*;
import com.cmc.ekyc.exception.BusinessException;
import com.cmc.ekyc.repository.*;
import com.cmc.ekyc.service.EkycService;
import com.cmc.ekyc.util.FileUtil;
import com.cmc.ekyc.validator.CCCDValidator;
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

    // -----------------------------------------------------------------------------
    // API MỚI DÀNH CHO BƯỚC 6: CHỈ SO SÁNH KHUÔN MẶT, KHÔNG LƯU DATABASE
    // -----------------------------------------------------------------------------
    @Override
    public AiFaceResponse verifyFaceOnly(MultipartFile cccdImage, MultipartFile selfieImage) {
        try {
            // Chỉ gọi AI đối sánh khuôn mặt
            AiFaceResponse faceResponse = aiClient.callFaceVerification(cccdImage, selfieImage);

            if (faceResponse == null) {
                throw new BusinessException("Không thể nhận phản hồi từ hệ thống AI.");
            }

            return faceResponse;
        } catch (Exception e) {
            throw new BusinessException("Lỗi trong quá trình so khớp khuôn mặt: " + e.getMessage());
        }
    }
}