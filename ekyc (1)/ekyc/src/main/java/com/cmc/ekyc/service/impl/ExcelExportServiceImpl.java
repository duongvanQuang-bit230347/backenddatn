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
}