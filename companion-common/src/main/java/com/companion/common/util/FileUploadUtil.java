package com.companion.common.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.UUID;

/**
 * 文件上传工具类
 */
@Slf4j
@Component
public class FileUploadUtil {

    @Value("${file.upload.base-path:uploads}")
    private String uploadBasePath;

    @Value("${file.upload.url-prefix:/static/uploads}")
    private String urlPrefix;

    /**
     * 上传单个文件
     *
     * @param file 上传的文件
     * @param directory 子目录（如 id-card, face-verify）
     * @return 文件URL（相对路径）
     */
    public String uploadFile(MultipartFile file, String directory) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        // 验证文件大小（限制5MB）
        long maxSize = 5 * 1024 * 1024; // 5MB
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("文件大小不能超过5MB");
        }

        try {
            // 创建目录
            String datePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String uploadDir = uploadBasePath + File.separator + directory + File.separator + datePath;
            File uploadDirFile = new File(uploadDir);
            if (!uploadDirFile.exists()) {
                boolean created = uploadDirFile.mkdirs();
                if (!created) {
                    throw new IOException("创建上传目录失败");
                }
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = originalFilename != null ?
                    originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            String newFileName = UUID.randomUUID() + fileExtension;

            // 保存文件
            String filePath = uploadDir + File.separator + newFileName;
            file.transferTo(new File(filePath));

            // 返回URL路径
            String url = urlPrefix + "/" + directory + "/" + datePath + "/" + newFileName;
            log.info("File uploaded successfully: {}", url);
            return url;
        } catch (IOException e) {
            log.error("File upload failed: ", e);
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 上传身份证照片（正反面）
     *
     * @param frontImage 正面照片
     * @param backImage 反面照片
     * @return 返回 {frontImageUrl, backImageUrl}
     */
    public IdCardImageResult uploadIdCardImages(MultipartFile frontImage, MultipartFile backImage) {
        String frontUrl = uploadFile(frontImage, "id-card");
        String backUrl = uploadFile(backImage, "id-card");

        return new IdCardImageResult(frontUrl, backUrl);
    }

    /**
     * 上传人脸照片
     *
     * @param faceImage 人脸照片
     * @return 人脸照片URL
     */
    public String uploadFaceImage(MultipartFile faceImage) {
        return uploadFile(faceImage, "face-verify");
    }

    /**
     * 身份证照片上传结果
     */
    public static class IdCardImageResult {
        public String frontImageUrl;
        public String backImageUrl;

        public IdCardImageResult(String frontImageUrl, String backImageUrl) {
            this.frontImageUrl = frontImageUrl;
            this.backImageUrl = backImageUrl;
        }

        public String getFrontImageUrl() {
            return frontImageUrl;
        }

        public String getBackImageUrl() {
            return backImageUrl;
        }
    }
}
