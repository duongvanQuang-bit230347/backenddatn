package com.cmc.ekyc.repository;

import com.cmc.ekyc.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // ====================================================================
    // ĐÃ SỬA: Bổ sung LEFT JOIN bảng CccdInformation và điều kiện tra cứu cccdNumber
    // ====================================================================
    @Query("SELECT c FROM Customer c LEFT JOIN c.cccdInformation cccd WHERE " +
            "(:keyword IS NULL OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR c.phone LIKE CONCAT('%', :keyword, '%') " +
            "OR cccd.cccdNumber LIKE CONCAT('%', :keyword, '%'))")
    List<Customer> searchCustomers(@Param("keyword") String keyword);
}