package com.cmc.ekyc.validator;

import com.cmc.ekyc.exception.BusinessException;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class CCCDValidator {
    public void validate(String cccdNumber) {
        if (!StringUtils.hasText(cccdNumber)) {
            throw new BusinessException("Không thể nhận diện hoặc trích xuất số CCCD từ ảnh đầu vào.");
        }
        // Biểu thức chính quy kiểm tra định dạng chính xác 12 chữ số [cite: 688, 750]
        if (!cccdNumber.matches("\\d{12}")) {
            throw new BusinessException("Số căn cước công dân trích xuất không hợp lệ (Phải bao gồm đúng 12 ký tự số).");
        }
    }
}