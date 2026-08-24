package com.cmc.ekyc.repository;

import com.cmc.ekyc.entity.EkycHistory;
import com.cmc.ekyc.enums.VerificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface EkycHistoryRepository extends JpaRepository<EkycHistory, Long> {

    @Query("SELECT h FROM EkycHistory h LEFT JOIN h.customer c WHERE " +
            "(:status IS NULL OR h.result = :status) AND " +
            "(:keyword IS NULL OR :keyword = '' " +
            "OR CAST(h.id AS string) LIKE CONCAT('%', :keyword, '%') " +
            "OR LOWER(h.cccdNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR CAST(h.similarityScore AS string) LIKE CONCAT('%', :keyword, '%') " +
            "OR CAST(h.verifyTime AS string) LIKE CONCAT('%', :keyword, '%') " +
            "OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<EkycHistory> searchHistory(@Param("status") VerificationStatus status,
                                    @Param("keyword") String keyword,
                                    Pageable pageable);

    Optional<EkycHistory> findFirstByCccdNumberOrderByVerifyTimeDesc(String cccdNumber);

    // ĐÃ THÊM: Lọc lịch sử eKYC trong một khoảng thời gian (Dành cho Biểu đồ)
    List<EkycHistory> findAllByVerifyTimeBetween(LocalDateTime startDate, LocalDateTime endDate);
}