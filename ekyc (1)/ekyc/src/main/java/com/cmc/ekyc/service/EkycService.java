package com.cmc.ekyc.service;

import com.cmc.ekyc.entity.CccdInformation;
import org.springframework.web.multipart.MultipartFile;
import com.cmc.ekyc.entity.EkycHistory;

public interface EkycService {
    CccdInformation processCccdOcr(MultipartFile file);
    EkycHistory verifyFaceAndSaveCustomer(MultipartFile cccdImage, MultipartFile selfieImage, String cccdDataJson, String currentUsername);
}