package com.cmc.ekyc.repository;

import com.cmc.ekyc.entity.EkycHistory;
import com.cmc.ekyc.enums.VerificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EkycHistoryRepository extends JpaRepository<EkycHistory, Long> {

    @Query("SELECT h FROM EkycHistory h WHERE " +
            "(:status IS NULL OR h.result = :status) AND " +
            "(:keyword IS NULL OR LOWER(h.customer.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(h.customer.email) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<EkycHistory> searchHistory(@Param("status") VerificationStatus status,
                                    @Param("keyword") String keyword,
                                    Pageable pageable);
}