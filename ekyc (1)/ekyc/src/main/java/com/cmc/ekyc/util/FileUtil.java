package com.cmc.ekyc.util;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Component
public class FileUtil {

    private final String uploadRoot = "uploads/";

    public String saveFile(MultipartFile file, String subFolder) throws IOException {
        String targetDir = uploadRoot + subFolder + "/";
        File folder = new File(targetDir);
        if (!folder.exists()) {
            folder.mkdirs(); // Tạo thư mục tự động nếu chưa tồn tại
        }

        String targetFileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path path = Paths.get(targetDir + targetFileName);

        Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
        return "/" + targetDir + targetFileName; // Trả về đường dẫn để lưu vào DB
    }
}