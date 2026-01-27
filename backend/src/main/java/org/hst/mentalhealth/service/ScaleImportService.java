package org.hst.mentalhealth.service;

import org.hst.mentalhealth.dto.ScaleImportResult;
import org.springframework.web.multipart.MultipartFile;

/**
 * 量表导入服务接口
 */
public interface ScaleImportService {
    
    /**
     * 从Excel文件导入量表
     * @param file Excel文件
     * @param createdBy 创建人ID
     * @return 导入结果
     */
    ScaleImportResult importFromExcel(MultipartFile file, Long createdBy);
    
    /**
     * 下载导入模板
     * @return 模板文件字节数组
     */
    byte[] downloadTemplate();
}
