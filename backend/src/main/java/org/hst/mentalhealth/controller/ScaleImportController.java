package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.ScaleImportResult;
import org.hst.mentalhealth.service.ScaleImportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 量表导入控制器
 */
@RestController
@RequestMapping("/scale/import")
@RequiredArgsConstructor
public class ScaleImportController {
    
    private final ScaleImportService scaleImportService;
    
    /**
     * 导入量表（Excel文件）
     */
    @PostMapping("/excel")
    public Result<ScaleImportResult> importFromExcel(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        
        if (file.isEmpty()) {
            return Result.error(400, "请选择要上传的文件", null);
        }
        
        String filename = file.getOriginalFilename();
        if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls"))) {
            return Result.error(400, "只支持Excel文件(.xlsx或.xls)", null);
        }
        
        Long userId = Long.parseLong(authentication.getName());
        ScaleImportResult result = scaleImportService.importFromExcel(file, userId);
        
        if (result.isSuccess()) {
            return Result.success(result);
        } else {
            return Result.error(400, result.getMessage(), result);
        }
    }
    
    /**
     * 下载导入模板
     */
    @GetMapping("/template")
    public ResponseEntity<byte[]> downloadTemplate() {
        byte[] template = scaleImportService.downloadTemplate();
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "scale_import_template.xlsx");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(template);
    }
}
