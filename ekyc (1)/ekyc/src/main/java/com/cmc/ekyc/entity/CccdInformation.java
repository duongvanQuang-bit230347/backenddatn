package com.cmc.ekyc.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "cccd_information")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CccdInformation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cccd_id")
    private Long id;

    @Column(name = "cccd_number", unique = true, nullable = false, length = 12) // Mã định danh chính [cite: 527]
    private String cccdNumber;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "date_of_birth", length = 10)
    private String dateOfBirth;

    @Column(length = 10)
    private String gender;

    @Column(length = 50)
    private String nationality;

    @Column(name = "place_of_origin", length = 255)
    private String placeOfOrigin;

    @Column(name = "place_of_residence", length = 255)
    private String placeOfResidence;

    @Column(name = "expiry_date", length = 10)
    private String expiryDate;

    @Column(name = "front_image_url", columnDefinition = "TEXT")
    private String frontImageUrl;

    @Column(name = "created_at")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}