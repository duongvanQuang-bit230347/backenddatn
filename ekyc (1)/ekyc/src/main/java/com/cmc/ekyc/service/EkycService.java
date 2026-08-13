package com.cmc.ekyc.service;

import com.cmc.ekyc.entity.CccdInformation;
import com.cmc.ekyc.entity.EkycHistory;
import org.springframework.web.multipart.MultipartFile;

public interface EkycService {

    CccdInformation processCccdOcr(MultipartFile file);

    EkycHistory verifyFaceAndSaveCustomer(
            Long customerId, // Nhận customerId từ Bước 1
            MultipartFile cccdImage,
            MultipartFile selfieImage,
            String cccdDataJson,
            String currentUsername
    );
}