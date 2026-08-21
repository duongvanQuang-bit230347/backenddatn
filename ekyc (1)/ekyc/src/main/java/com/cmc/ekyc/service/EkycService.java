package com.cmc.ekyc.service;

import com.cmc.ekyc.entity.CccdInformation;
import com.cmc.ekyc.entity.EkycHistory;
import org.springframework.web.multipart.MultipartFile;
import com.cmc.ekyc.dto.response.AiFaceResponse;

public interface EkycService {

    CccdInformation processCccdOcr(MultipartFile file);
    AiFaceResponse verifyFaceOnly(MultipartFile cccdImage, MultipartFile selfieImage, String cccdNumber);


}
