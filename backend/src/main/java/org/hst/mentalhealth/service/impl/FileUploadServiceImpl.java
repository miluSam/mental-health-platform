package org.hst.mentalhealth.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.service.FileUploadService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 文件上传服务实现
 */
@Slf4j
@Service
public class FileUploadServiceImpl implements FileUploadService {
    
    @Value("${upload.dir:uploads}")
    private String uploadDir;
    
    @Value("${upload.max-size:10485760}")
    private long maxSize;
    
    @Value("${upload.allowed-types:image/jpeg,image/png,image/gif,image/webp}")
    private String allowedTypes;
    
    @Override
    public String uploadFile(MultipartFile file, String subDir) {
        validateFile(file);
        
        try {
            // 生成存储路径：uploads/subDir/yyyy/MM/
            String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
            Path targetDir = Paths.get(uploadDir, subDir, datePath);
            
            if (!Files.exists(targetDir)) {
                Files.createDirectories(targetDir);
            }
            
            // 生成唯一文件名
            String originalName = file.getOriginalFilename();
            String extension = getFileExtension(originalName);
            String newFileName = UUID.randomUUID().toString().replace("-", "") + extension;
            
            Path targetFile = targetDir.resolve(newFileName);
            file.transferTo(targetFile.toFile());
            
            // 返回相对URL路径
            String relativePath = "/" + uploadDir + "/" + subDir + "/" + datePath + "/" + newFileName;
            log.info("文件上传成功: {}", relativePath);
            
            return relativePath;
            
        } catch (IOException e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }
    
    @Override
    public List<String> uploadFiles(MultipartFile[] files, String subDir) {
        List<String> urls = new ArrayList<>();
        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                urls.add(uploadFile(file, subDir));
            }
        }
        return urls;
    }
    
    @Override
    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return;
        }
        
        try {
            // 移除开头的斜杠
            String relativePath = fileUrl.startsWith("/") ? fileUrl.substring(1) : fileUrl;
            Path filePath = Paths.get(relativePath);
            
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                log.info("文件删除成功: {}", fileUrl);
            }
        } catch (IOException e) {
            log.warn("文件删除失败: {}", e.getMessage());
        }
    }
    
    @Override
    public Map<String, Object> uploadMarkdownFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new RuntimeException("文件不能为空");
        }
        
        String originalName = file.getOriginalFilename();
        if (originalName == null || (!originalName.endsWith(".md") && !originalName.endsWith(".markdown"))) {
            throw new RuntimeException("请上传Markdown文件(.md或.markdown)");
        }
        
        try {
            // 读取Markdown内容
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            
            Map<String, Object> result = new HashMap<>();
            result.put("content", content);
            result.put("fileName", originalName);
            
            return result;
            
        } catch (IOException e) {
            log.error("读取Markdown文件失败: {}", e.getMessage(), e);
            throw new RuntimeException("读取Markdown文件失败: " + e.getMessage());
        }
    }
    
    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new RuntimeException("文件不能为空");
        }
        
        if (file.getSize() > maxSize) {
            throw new RuntimeException("文件大小超过限制（最大" + (maxSize / 1024 / 1024) + "MB）");
        }
        
        String contentType = file.getContentType();
        if (contentType != null && !allowedTypes.contains(contentType)) {
            // 对于图片类型进行严格检查
            if (contentType.startsWith("image/") && !allowedTypes.contains(contentType)) {
                throw new RuntimeException("不支持的图片格式: " + contentType);
            }
        }
    }
    
    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf("."));
    }
}
