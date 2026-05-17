package com.ruoximall.common.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    /**
     * 上传文件到 MinIO
     * @param file       文件
     * @param subDir     子目录（如 product, detail）
     * @return 文件访问 URL
     */
    String upload(MultipartFile file, String subDir);

    /**
     * 从 MinIO 删除文件
     * @param fileUrl 文件完整 URL
     */
    void delete(String fileUrl);
}
