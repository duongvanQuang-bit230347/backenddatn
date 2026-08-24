package com.cmc.ekyc.repository;

import com.cmc.ekyc.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @Query("SELECT c FROM Customer c LEFT JOIN c.cccdInformation cccd WHERE " +
            "(:keyword IS NULL OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR c.phone LIKE CONCAT('%', :keyword, '%') " +
            "OR cccd.cccdNumber LIKE CONCAT('%', :keyword, '%'))")
    List<Customer> searchCustomers(@Param("keyword") String keyword);

    // ĐÃ THÊM: Lọc khách hàng đăng ký trong một khoảng thời gian (Dành cho Biểu đồ)
    List<Customer> findAllByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
}