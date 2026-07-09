package com.cmc.ekyc.repository;

import com.cmc.ekyc.entity.CccdInformation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CccdInformationRepository extends JpaRepository<CccdInformation, Long> {
    Optional<CccdInformation> findByCccdNumber(String cccdNumber);
}