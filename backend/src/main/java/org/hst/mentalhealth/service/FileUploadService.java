package org.hst.mentalhealth.service;

import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;

/**
 * 文件上传服务接口
 */
public interface FileUploadService {
    
    /**
     * 上传单个文件
     * @param file 文件
     * @param subDir 子目录（如 images, articles）
     * @return 文件访问URL
     */
    String uploadFile(MultipartFile file, String subDir);
    
    /**
     * 上传多个文件
     * @param files 文件列表
     * @param subDir 子目录
     * @return 文件访问URL列表
     */
    List<String> uploadFiles(MultipartFile[] files, String subDir);
    
    /**
     * 删除文件
     * @param fileUrl 文件URL
     */
    void deleteFile(String fileUrl);
    
    /**
     * 上传Markdown文件并解析
     * @param file Markdown文件
     * @return 包含content和images的Map
     */
    Map<String, Object> uploadMarkdownFile(MultipartFile file);
}
