package com.cmc.ekyc.service.impl;

import com.cmc.ekyc.entity.Customer;
import com.cmc.ekyc.repository.CustomerRepository;
import com.cmc.ekyc.service.ExcelExportService;
import com.cmc.ekyc.util.ExcelUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.ByteArrayInputStream;
import java.util.List;

@Service
public class ExcelExportServiceImpl implements ExcelExportService {

    private final CustomerRepository customerRepository;
    private final ExcelUtil excelUtil;

    public ExcelExportServiceImpl(CustomerRepository customerRepository, ExcelUtil excelUtil) {
        this.customerRepository = customerRepository;
        this.excelUtil = excelUtil;
    }

    @Override
    @Transactional(readOnly = true)
    public ByteArrayInputStream exportCustomersToExcel() {
        // Lấy tất cả danh sách hồ sơ hiện tại có trong DB
        List<Customer> customers = customerRepository.findAll();
        // Đẩy luồng sang Utility bọc lại thành tệp nhị phân Excel
        return excelUtil.customersToExcel(customers);
    }
    @Override
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public java.io.ByteArrayInputStream exportCustomersToCsv() {
        List<Customer> customers = customerRepository.findAll();
        StringBuilder csvContent = new StringBuilder();

        // Thêm ký tự UTF-8 BOM (\ufeff) để Excel hiển thị đúng font tiếng Việt có dấu
        csvContent.append('\ufeff');

        // 1. Tạo hàng tiêu đề (Header Columns)
        csvContent.append("STT,Mã Khách Hàng,Họ Và Tên,Số Điện Thoại,Email,Số CCCD Định Danh,Trạng Thái\n");

        // 2. Đổ dữ liệu từng dòng
        for (int i = 0; i < customers.size(); i++) {
            Customer c = customers.get(i);
            String cccdNum = (c.getCccdInformation() != null) ? c.getCccdInformation().getCccdNumber() : "N/A";
            String phone = (c.getPhone() != null) ? c.getPhone() : "Chưa cập nhật";
            String email = (c.getEmail() != null) ? c.getEmail() : "Chưa cập nhật";

            csvContent.append(i + 1).append(",")
                    .append(c.getId()).append(",")
                    .append(c.getFullName()).append(",")
                    .append(phone).append(",")
                    .append(email).append(",")
                    .append("'").append(cccdNum).append("',") // Thêm dấu nháy đơn để tránh Excel biến số CCCD thành số mũ
                    .append("Verified\n");
        }

        return new java.io.ByteArrayInputStream(csvContent.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}