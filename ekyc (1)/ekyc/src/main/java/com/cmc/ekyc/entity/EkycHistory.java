package com.cmc.ekyc.entity;

import com.cmc.ekyc.enums.VerificationStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import com.cmc.ekyc.enums.VerificationStatus;
@Entity
@Table(name = "ekyc_histories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EkycHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "verification_id")
    private Long id;

    @Column(name = "cccd_number", length = 20)
    private String cccdNumber;

    @ManyToOne
    @JoinColumn(name = "customer_id") // Khách hàng có thể eKYC nhiều lần (1-N) [cite: 970]
    private Customer customer;

    @Column(name = "face_image_url", columnDefinition = "TEXT") // Đường dẫn lưu tệp chân dung selfie [cite: 918]
    private String faceImageUrl;

    @Column(name = "similarity_score")
    private Float similarityScore; // Điểm số đối sánh trả về từ lõi AI [cite: 919]

    @Column(name = "threshold")
    private Float threshold; // Ngưỡng chấp nhận (ví dụ: 0.60) [cite: 919]

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_result", length = 20)
    private VerificationStatus result; // MATCHED hoặc NOT_MATCHED [cite: 919]

    @Column(name = "verify_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime verifyTime;

    @PrePersist
    protected void onCreate() {
        this.verifyTime = LocalDateTime.now();
    }
}