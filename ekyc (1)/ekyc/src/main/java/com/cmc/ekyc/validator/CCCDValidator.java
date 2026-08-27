package com.cmc.ekyc.validator;

import com.cmc.ekyc.exception.BusinessException;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Component
public class CCCDValidator {
    // ĐÃ SỬA HÀM NÀY
    public void validate(String cccdNumber) {
        if (!StringUtils.hasText(cccdNumber)) {
            throw new BusinessException("CARD_DETECTION_FAILED: Hệ thống không nhận diện được số Căn cước công dân trong ảnh.");
        }

        String cleanNumber = cccdNumber.trim();

        if (!cleanNumber.matches("\\d{12}")) {
            throw new BusinessException("CARD_DETECTION_FAILED: Số căn cước công dân trích xuất không hợp lệ (Phải bao gồm đúng 12 ký tự số).");
        }
    }

    private final DateTimeFormatter expiryFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public void validateExpiryDate(String expiryDateStr) {
        // Nếu kết quả trả về rỗng hoặc thẻ thuộc diện "Vô thời hạn" (vẫn có trường hợp trên phôi cũ) thì bỏ qua
        if (!StringUtils.hasText(expiryDateStr) || expiryDateStr.equalsIgnoreCase("vô thời hạn")) {
            return;
        }

        try {
            // Chuyển chuỗi định dạng dd/MM/yyyy thành đối tượng LocalDate
            LocalDate expiryDate = LocalDate.parse(expiryDateStr.trim(), expiryFormatter);

            // So sánh: Nếu ngày hết hạn nằm trước ngày hiện tại -> Báo lỗi
            if (expiryDate.isBefore(LocalDate.now())) {
                throw new BusinessException("Hệ thống từ chối xử lý: Thẻ Căn cước công dân của khách hàng đã hết hạn sử dụng (" + expiryDateStr + ").");
            }
        } catch (DateTimeParseException e) {
            // Nếu chuỗi ngày tháng bị lỗi format do mô hình OCR nhận diện sai ký tự,
            // ta không block luồng để nhân viên có thể sửa lại thủ công ở màn hình sau
        }
    }
}