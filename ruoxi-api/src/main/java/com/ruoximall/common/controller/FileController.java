package com.ruoximall.common.controller;

import com.ruoximall.common.Result;
import com.ruoximall.common.exception.BusinessException;
import com.ruoximall.common.service.FileService;
import com.ruoximall.security.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

@Tag(name = "文件管理", description = "文件上传（MinIO）")
@RestController
@RequestMapping("/admin/file")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
            "image/jpeg", "image/png", "image/gif", "image/webp", "image/bmp");
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB

    @Operation(summary = "上传图片")
    @PostMapping("/upload/image")
    public Result<String> uploadImage(@RequestParam MultipartFile file,
                                       @RequestParam(defaultValue = "product") String dir) {
        if (!UserContext.isAdmin()) throw new BusinessException(403, "无权限");
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException(400, "文件大小不能超过 10MB");
        }
        if (!ALLOWED_IMAGE_TYPES.contains(file.getContentType())) {
            throw new BusinessException(400, "仅支持 JPEG/PNG/GIF/WebP/BMP 格式");
        }
        String url = fileService.upload(file, dir);
        return Result.success(url);
    }

    @Operation(summary = "上传多张图片")
    @PostMapping("/upload/images")
    public Result<List<String>> uploadImages(@RequestParam List<MultipartFile> files,
                                              @RequestParam(defaultValue = "product") String dir) {
        if (!UserContext.isAdmin()) throw new BusinessException(403, "无权限");
        List<String> urls = files.stream().map(file -> {
            if (file.getSize() > MAX_FILE_SIZE) {
                throw new BusinessException(400, "文件大小不能超过 10MB");
            }
            if (!ALLOWED_IMAGE_TYPES.contains(file.getContentType())) {
                throw new BusinessException(400, "仅支持 JPEG/PNG/GIF/WebP/BMP 格式");
            }
            return fileService.upload(file, dir);
        }).toList();
        return Result.success(urls);
    }
}
