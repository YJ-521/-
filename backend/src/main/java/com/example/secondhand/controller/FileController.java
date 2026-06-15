package com.example.secondhand.controller;

import com.example.secondhand.dto.Result;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * 文件上传控制器
 * 处理商品图片上传，支持多文件上传
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    @Value("${file.upload-path:./uploads}")
    private String uploadPath;

    // 允许的图片类型
    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg", "image/png", "image/gif", "image/webp"
    );

    // 单文件最大 5MB
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    /**
     * 上传单张图片
     */
    @PostMapping("/upload")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file,
                                               HttpSession session) {
        // 检查登录
        if (session.getAttribute("userId") == null) {
            return Result.error(401, "请先登录");
        }

        // 验证文件
        if (file.isEmpty()) {
            return Result.error("请选择文件");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            return Result.error("文件大小不能超过5MB");
        }
        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            return Result.error("只支持 JPG、PNG、GIF、WebP 格式");
        }

        try {
            // 生成唯一文件名
            String originalName = file.getOriginalFilename();
            String extension = "";
            if (originalName != null && originalName.contains(".")) {
                extension = originalName.substring(originalName.lastIndexOf("."));
            }
            String newFileName = UUID.randomUUID().toString() + extension;

            // 按日期创建子目录
            String dateDir = java.time.LocalDate.now().toString();
            Path dirPath = Paths.get(uploadPath, dateDir);
            Files.createDirectories(dirPath);

            // 保存文件
            Path filePath = dirPath.resolve(newFileName);
            file.transferTo(filePath.toFile());

            // 返回可访问的URL
            String url = "/uploads/" + dateDir + "/" + newFileName;
            Map<String, String> result = new HashMap<>();
            result.put("url", url);
            result.put("fileName", originalName);

            return Result.success("上传成功", result);
        } catch (IOException e) {
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 上传多张图片
     */
    @PostMapping("/upload-multi")
    public Result<List<Map<String, String>>> uploadMulti(@RequestParam("files") MultipartFile[] files,
                                                           HttpSession session) {
        if (session.getAttribute("userId") == null) {
            return Result.error(401, "请先登录");
        }

        List<Map<String, String>> results = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file.isEmpty()) continue;
            try {
                String originalName = file.getOriginalFilename();
                String extension = "";
                if (originalName != null && originalName.contains(".")) {
                    extension = originalName.substring(originalName.lastIndexOf("."));
                }
                String newFileName = UUID.randomUUID().toString() + extension;

                String dateDir = java.time.LocalDate.now().toString();
                Path dirPath = Paths.get(uploadPath, dateDir);
                Files.createDirectories(dirPath);

                Path filePath = dirPath.resolve(newFileName);
                file.transferTo(filePath.toFile());

                String url = "/uploads/" + dateDir + "/" + newFileName;
                Map<String, String> result = new HashMap<>();
                result.put("url", url);
                result.put("fileName", originalName);
                results.add(result);
            } catch (IOException e) {
                // 单文件失败不影响其他文件
                Map<String, String> errorResult = new HashMap<>();
                errorResult.put("error", e.getMessage());
                results.add(errorResult);
            }
        }
        return Result.success(results);
    }
}
