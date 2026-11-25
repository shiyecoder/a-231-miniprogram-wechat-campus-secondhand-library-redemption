package com.campus.book.controller;

import com.campus.book.service.FileService;
import com.campus.book.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传控制器
 */
@RestController
@RequestMapping("/api/file")
public class FileController {
    @Autowired
    private FileService fileService;

    /** 通用文件上传 */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file,
                                @RequestParam(defaultValue = "common") String type) {
        try {
            String path = fileService.upload(file, type);
            return Result.success("上传成功", path);
        } catch (Exception e) {
            return Result.error("上传失败：" + e.getMessage());
        }
    }
}
