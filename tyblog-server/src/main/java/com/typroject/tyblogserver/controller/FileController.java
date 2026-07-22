package com.typroject.tyblogserver.controller;

import com.typroject.tyblogcore.result.Result;
import com.typroject.tyblogserver.config.UploadConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
public class FileController {

    private final UploadConfig uploadConfig;

    @PostMapping("/upload")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) throws IOException {
        // 创建目录
        File dir = new File(uploadConfig.getPath());
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 生成文件名
        String originalName = file.getOriginalFilename();
        String suffix = originalName.substring(originalName.lastIndexOf("."));
        String fileName = UUID.randomUUID().toString() + suffix;

        // 保存文件
        File dest = new File(dir, fileName);
        file.transferTo(dest);

        // 返回访问URL
        Map<String, String> result = new HashMap<>();
        result.put("url", uploadConfig.getUrlPrefix() + fileName);
        result.put("name", fileName);

        return Result.success(result);
    }
}