package com.cmc.ekyc.repository;

import com.cmc.ekyc.entity.EkycHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EkycHistoryRepository extends JpaRepository<EkycHistory, Long> {
}