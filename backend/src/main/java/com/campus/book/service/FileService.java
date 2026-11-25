package com.campus.book.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 文件上传服务 - 处理图片和文件上传
 */
@Service
public class FileService {

    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 上传文件
     * @param file 上传的文件
     * @param subDir 子目录（如 avatar, book, auth, banner）
     * @return 文件访问路径
     */
    public String upload(MultipartFile file, String subDir) throws IOException {
        if (file.isEmpty()) {
            throw new IOException("上传文件为空");
        }
        // 获取原始文件名和扩展名
        String originalName = file.getOriginalFilename();
        String ext = "";
        if (originalName != null && originalName.contains(".")) {
            ext = originalName.substring(originalName.lastIndexOf("."));
        }
        // 生成唯一文件名
        String fileName = UUID.randomUUID().toString().replace("-", "") + ext;
        // 创建目录
        String dirPath = uploadPath + subDir + "/";
        File dir = new File(dirPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        // 保存文件
        File destFile = new File(dirPath + fileName);
        file.transferTo(destFile);
        // 返回访问路径（不含 /uploads/ 前缀，前端自行拼接）
        return subDir + "/" + fileName;
    }
}
