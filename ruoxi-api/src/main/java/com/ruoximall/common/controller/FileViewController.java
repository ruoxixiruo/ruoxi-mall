package com.ruoximall.common.controller;

import com.ruoximall.common.config.MinioConfig;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.InputStream;

@Slf4j
@Tag(name = "文件查看", description = "通过后端代理查看 MinIO 图片")
@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
public class FileViewController {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;

    @Operation(summary = "查看图片（代理 MinIO）")
    @GetMapping("/{subDir}/{fileName:.+}")
    public ResponseEntity<byte[]> viewImage(@PathVariable String subDir, @PathVariable String fileName) {
        String objectName = subDir + "/" + fileName;
        try (InputStream stream = minioClient.getObject(GetObjectArgs.builder()
                .bucket(minioConfig.getBucket())
                .object(objectName)
                .build())) {
            byte[] bytes = stream.readAllBytes();
            String contentType = guessContentType(fileName);
            return ResponseEntity.ok().contentType(MediaType.parseMediaType(contentType)).body(bytes);
        } catch (Exception e) {
            log.error("读取图片失败: {}", objectName, e);
            return ResponseEntity.notFound().build();
        }
    }

    private String guessContentType(String fileName) {
        if (fileName == null) return "application/octet-stream";
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".gif")) return "image/gif";
        if (lower.endsWith(".webp")) return "image/webp";
        if (lower.endsWith(".bmp")) return "image/bmp";
        return "application/octet-stream";
    }
}
