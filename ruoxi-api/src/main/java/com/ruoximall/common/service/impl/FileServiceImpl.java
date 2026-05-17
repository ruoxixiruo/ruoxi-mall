package com.ruoximall.common.service.impl;

import com.ruoximall.common.config.MinioConfig;
import com.ruoximall.common.exception.BusinessException;
import com.ruoximall.common.service.FileService;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;

    @Override
    public String upload(MultipartFile file, String subDir) {
        if (file.isEmpty()) {
            throw new BusinessException(400, "文件不能为空");
        }

        String originalName = file.getOriginalFilename();
        String extension = "";
        if (originalName != null && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf("."));
        }
        String objectName = subDir + "/" + UUID.randomUUID().toString().replace("-", "") + extension;

        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(minioConfig.getBucket())
                    .object(objectName)
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());
        } catch (Exception e) {
            log.error("MinIO 上传失败", e);
            throw new BusinessException(500, "文件上传失败");
        }

        if (minioConfig.getPublicEndpoint() != null && !minioConfig.getPublicEndpoint().isBlank()) {
            // MinIO 直连: endpoint/bucket/objectName
            return minioConfig.getPublicEndpoint() + "/" + minioConfig.getBucket() + "/" + objectName;
        } else {
            // 后端代理: /api/file/objectName
            return "/api/file/" + objectName;
        }
    }

    @Override
    public void delete(String fileUrl) {
        if (fileUrl == null || fileUrl.isBlank()) {
            return;
        }
        // 尝试从多种 URL 格式中提取 objectName
        String objectName = extractObjectName(fileUrl);
        if (objectName == null) {
            return;
        }
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(minioConfig.getBucket())
                    .object(objectName)
                    .build());
        } catch (Exception e) {
            log.error("MinIO 删除失败: {}", fileUrl, e);
        }
    }

    private String extractObjectName(String fileUrl) {
        if (fileUrl == null) return null;
        // 代理路径格式: /api/file/objectName
        if (fileUrl.startsWith("/api/file/")) {
            return fileUrl.substring("/api/file/".length());
        }
        // MinIO 直连格式: endpoint/bucket/objectName
        for (String ep : new String[]{minioConfig.getEndpoint(), minioConfig.getPublicEndpoint()}) {
            if (ep != null && !ep.isBlank()) {
                String prefix = ep + "/" + minioConfig.getBucket() + "/";
                if (fileUrl.startsWith(prefix)) {
                    return fileUrl.substring(prefix.length());
                }
            }
        }
        return null;
    }
}
