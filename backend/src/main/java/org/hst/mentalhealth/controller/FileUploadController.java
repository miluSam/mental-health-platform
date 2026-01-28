package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.service.FileUploadService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 文件上传控制器
 */
@Slf4j
@RestController
@RequestMapping("/upload")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class FileUploadController {
    
    private final FileUploadService fileUploadService;
    
    /**
     * 上传图片
     */
    @PostMapping("/image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            String url = fileUploadService.uploadFile(file, "images");
            return Result.success("上传成功", url);
        } catch (Exception e) {
            log.error("图片上传失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 上传多张图片
     */
    @PostMapping("/images")
    public Result<List<String>> uploadImages(@RequestParam("files") MultipartFile[] files) {
        try {
            List<String> urls = fileUploadService.uploadFiles(files, "images");
            return Result.success("上传成功", urls);
        } catch (Exception e) {
            log.error("图片批量上传失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 上传文章封面图
     */
    @PostMapping("/thumbnail")
    public Result<String> uploadThumbnail(@RequestParam("file") MultipartFile file) {
        try {
            String url = fileUploadService.uploadFile(file, "thumbnails");
            return Result.success("上传成功", url);
        } catch (Exception e) {
            log.error("封面图上传失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 上传Markdown文件
     */
    @PostMapping("/markdown")
    public Result<Map<String, Object>> uploadMarkdown(@RequestParam("file") MultipartFile file) {
        try {
            Map<String, Object> result = fileUploadService.uploadMarkdownFile(file);
            return Result.success("上传成功", result);
        } catch (Exception e) {
            log.error("Markdown文件上传失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 删除文件
     */
    @DeleteMapping
    public Result<String> deleteFile(@RequestParam String fileUrl) {
        try {
            fileUploadService.deleteFile(fileUrl);
            return Result.success("删除成功");
        } catch (Exception e) {
            log.error("文件删除失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
}
