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
import com.cmc.ekyc.enums.VerificationStatus;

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
// 2. Kiểm tra nếu AI trả về rỗng hoàn toàn (Ảnh không phải CCCD/Bị lóa mờ nặng)
        if (aiResponse == null) {
            throw new BusinessException("CARD_DETECTION_FAILED: Hệ thống không thể trích xuất dữ liệu từ ảnh này.");
        }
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
    // ĐÃ SỬA: LƯU LỊCH SỬ ĐỐI CHIẾU NGAY LẬP TỨC (BẤT KỂ THÀNH CÔNG HAY THẤT BẠI)
    // -----------------------------------------------------------------------------
    @Override
    @Transactional // Bắt buộc phải có chữ này vì ta có ghi vào Database
    public AiFaceResponse verifyFaceOnly(MultipartFile cccdImage, MultipartFile selfieImage, String cccdNumber) {
        try {
            // 1. Gọi AI đối sánh khuôn mặt
            AiFaceResponse faceResponse = aiClient.callFaceVerification(cccdImage, selfieImage);

            if (faceResponse == null) {
                throw new BusinessException("Không thể nhận phản hồi từ hệ thống AI.");
            }

            // 2. Lấy điểm số từ AI trả về
            Float rawScore = faceResponse.getSimilarityScore() != null ? faceResponse.getSimilarityScore() : 0f;
            Float score = (rawScore <= 1.0f && rawScore > 0f) ? rawScore * 100.0f : rawScore;

            VerificationStatus status = (score >= 60.0f) ? VerificationStatus.MATCHED : VerificationStatus.NOT_MATCHED;

            // 3. Lưu ảnh Selfie lại làm bằng chứng lưu trữ
            String selfiePath = fileUtil.saveFile(selfieImage, "selfie_log");

            // 4. Tạo và lưu ngay 1 bản Lịch sử ẩn danh xuống Database
            EkycHistory history = EkycHistory.builder()
                    .customer(null) // Khách hàng chưa đăng ký xong nên ID tạm thời là rỗng
                    .cccdNumber(cccdNumber)
                    .faceImageUrl(selfiePath)
                    .similarityScore(score)
                    .threshold(60.0f)
                    .result(status)
                    .build();
            historyRepository.save(history);

            return faceResponse;
        } catch (Exception e) {
            throw new BusinessException("Lỗi trong quá trình so khớp khuôn mặt: " + e.getMessage());
        }
    }
}