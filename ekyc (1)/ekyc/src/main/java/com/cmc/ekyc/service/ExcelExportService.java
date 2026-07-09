package com.cmc.ekyc.service;

import java.io.ByteArrayInputStream;

public interface ExcelExportService {
    ByteArrayInputStream exportCustomersToExcel();
    java.io.ByteArrayInputStream exportCustomersToCsv();
}