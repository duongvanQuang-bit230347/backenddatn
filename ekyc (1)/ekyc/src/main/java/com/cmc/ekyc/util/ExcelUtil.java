package com.cmc.ekyc.util;

import com.cmc.ekyc.entity.Customer;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Component
public class ExcelUtil {

    public ByteArrayInputStream customersToExcel(List<Customer> customers) {
        // Khởi tạo một Workbook Excel mới định dạng .xlsx
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Danh Sách Khách Hàng eKYC");

            // 1. Tạo hàng Tiêu đề (Header Row)
            Row headerRow = sheet.createRow(0);
            String[] headers = {"STT", "Mã Khách Hàng", "Họ Và Tên", "Số Điện Thoại", "Email", "Số CCCD Định Danh"};

            // Định dạng font chữ đậm cho tiêu đề cho chuyên nghiệp
            CellStyle headerCellStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerCellStyle.setFont(headerFont);

            for (int col = 0; col < headers.length; col++) {
                Cell cell = headerRow.createCell(col);
                cell.setCellValue(headers[col]);
                cell.setCellStyle(headerCellStyle);
            }

            // 2. Điền dữ liệu (Data Rows) từ danh sách Customer nhận được
            int rowIdx = 1;
            for (int i = 0; i < customers.size(); i++) {
                Customer customer = customers.get(i);
                Row row = sheet.createRow(rowIdx++);

                row.createCell(0).setCellValue(i + 1); // Số thứ tự tăng dần
                row.createCell(1).setCellValue(customer.getId());
                row.createCell(2).setCellValue(customer.getFullName());
                row.createCell(3).setCellValue(customer.getPhone() != null ? customer.getPhone() : "Chưa cập nhật");
                row.createCell(4).setCellValue(customer.getEmail() != null ? customer.getEmail() : "Chưa cập nhật");

                if (customer.getCccdInformation() != null) {
                    row.createCell(5).setCellValue(customer.getCccdInformation().getCccdNumber());
                } else {
                    row.createCell(5).setCellValue("N/A");
                }
            }

            // Tự động căn chỉnh độ rộng cột theo nội dung chữ
            for (int col = 0; col < headers.length; col++) {
                sheet.autoSizeColumn(col);
            }

            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException("Lỗi trong quá trình kết xuất và sinh cấu trúc tệp tin Excel: " + e.getMessage());
        }
    }
}