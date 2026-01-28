package org.hst.mentalhealth.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.service.FileUploadService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

/**
 * 文件上传服务实现
 */
@Slf4j
@Service
public class FileUploadServiceImpl implements FileUploadService {
    
    @Value("${upload.dir:uploads}")
    private String uploadDir;
    
    @Value("${upload.max-size:52428800}")
    private long maxSize; // 默认50MB
    
    @Value("${upload.allowed-types:image/jpeg,image/png,image/gif,image/webp}")
    private String allowedTypes;
    
    // 压缩后的最大宽度
    private static final int MAX_WIDTH = 1200;
    // 压缩后的最大高度
    private static final int MAX_HEIGHT = 800;
    // JPEG压缩质量
    private static final float JPEG_QUALITY = 0.8f;
    
    @Override
    public String uploadFile(MultipartFile file, String subDir) {
        validateFile(file);
        
        try {
            // 生成存储路径：uploads/subDir/yyyy/MM/
            String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
            
            // 使用绝对路径
            Path baseDir = Paths.get(System.getProperty("user.dir"), uploadDir, subDir, datePath);
            
            if (!Files.exists(baseDir)) {
                Files.createDirectories(baseDir);
                log.info("创建目录: {}", baseDir);
            }
            
            // 生成唯一文件名
            String originalName = file.getOriginalFilename();
            String extension = getFileExtension(originalName);
            String newFileName = UUID.randomUUID().toString().replace("-", "") + extension;
            
            Path targetFile = baseDir.resolve(newFileName);
            
            // 判断是否为图片，如果是则压缩
            String contentType = file.getContentType();
            if (contentType != null && contentType.startsWith("image/") && !contentType.equals("image/gif")) {
                // 压缩图片
                compressAndSaveImage(file, targetFile, contentType);
            } else {
                // 非图片或GIF直接保存
                Files.copy(file.getInputStream(), targetFile);
            }
            
            // 返回相对URL路径
            String relativePath = "/" + uploadDir + "/" + subDir + "/" + datePath + "/" + newFileName;
            log.info("文件上传成功: {}", relativePath);
            
            return relativePath;
            
        } catch (IOException e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 压缩并保存图片
     */
    private void compressAndSaveImage(MultipartFile file, Path targetFile, String contentType) throws IOException {
        BufferedImage originalImage = ImageIO.read(file.getInputStream());
        if (originalImage == null) {
            // 无法读取为图片，直接保存原文件
            Files.copy(file.getInputStream(), targetFile);
            return;
        }
        
        int originalWidth = originalImage.getWidth();
        int originalHeight = originalImage.getHeight();
        
        // 计算缩放比例
        double scale = 1.0;
        if (originalWidth > MAX_WIDTH || originalHeight > MAX_HEIGHT) {
            double widthScale = (double) MAX_WIDTH / originalWidth;
            double heightScale = (double) MAX_HEIGHT / originalHeight;
            scale = Math.min(widthScale, heightScale);
        }
        
        int newWidth = (int) (originalWidth * scale);
        int newHeight = (int) (originalHeight * scale);
        
        // 创建缩放后的图片
        BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, 
            contentType.equals("image/png") ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB);
        Graphics2D g = resizedImage.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.drawImage(originalImage, 0, 0, newWidth, newHeight, null);
        g.dispose();
        
        // 保存图片
        String formatName = contentType.equals("image/png") ? "png" : "jpg";
        
        if (formatName.equals("jpg")) {
            // JPEG使用压缩质量
            saveJpegWithQuality(resizedImage, targetFile.toFile(), JPEG_QUALITY);
        } else {
            // PNG直接保存
            ImageIO.write(resizedImage, formatName, targetFile.toFile());
        }
        
        log.info("图片压缩完成: {}x{} -> {}x{}", originalWidth, originalHeight, newWidth, newHeight);
    }
    
    /**
     * 以指定质量保存JPEG图片
     */
    private void saveJpegWithQuality(BufferedImage image, File outputFile, float quality) throws IOException {
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
        if (!writers.hasNext()) {
            throw new IOException("No JPEG writer found");
        }
        
        ImageWriter writer = writers.next();
        ImageWriteParam param = writer.getDefaultWriteParam();
        param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        param.setCompressionQuality(quality);
        
        try (ImageOutputStream ios = ImageIO.createImageOutputStream(outputFile)) {
            writer.setOutput(ios);
            writer.write(null, new IIOImage(image, null, null), param);
        } finally {
            writer.dispose();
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
