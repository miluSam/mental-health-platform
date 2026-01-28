package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.service.DataManageService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 数据管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin/data")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class DataManageController {
    
    private final DataManageService dataManageService;
    
    /**
     * 获取全校心理健康整体状况
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverallMentalHealthStatus() {
        try {
            Map<String, Object> status = dataManageService.getOverallMentalHealthStatus();
            return Result.success(status);
        } catch (Exception e) {
            log.error("获取整体状况失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取各年级风险分布
     */
    @GetMapping("/risk/grade")
    public Result<Map<String, Object>> getRiskDistributionByGrade() {
        try {
            Map<String, Object> distribution = dataManageService.getRiskDistributionByGrade();
            return Result.success(distribution);
        } catch (Exception e) {
            log.error("获取年级风险分布失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取各专业风险分布
     */
    @GetMapping("/risk/major")
    public Result<Map<String, Object>> getRiskDistributionByMajor() {
        try {
            Map<String, Object> distribution = dataManageService.getRiskDistributionByMajor();
            return Result.success(distribution);
        } catch (Exception e) {
            log.error("获取专业风险分布失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取年度变化趋势
     */
    @GetMapping("/trend/{year}")
    public Result<Map<String, Object>> getYearlyTrend(@PathVariable Integer year) {
        try {
            Map<String, Object> trend = dataManageService.getYearlyTrend(year);
            return Result.success(trend);
        } catch (Exception e) {
            log.error("获取年度趋势失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取当前年度变化趋势
     */
    @GetMapping("/trend")
    public Result<Map<String, Object>> getCurrentYearTrend() {
        try {
            Map<String, Object> trend = dataManageService.getYearlyTrend(LocalDateTime.now().getYear());
            return Result.success(trend);
        } catch (Exception e) {
            log.error("获取当前年度趋势失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 生成全校心理健康分析报告
     */
    @GetMapping("/report")
    public Result<Map<String, Object>> generateSchoolReport() {
        try {
            Map<String, Object> report = dataManageService.generateSchoolReport();
            return Result.success(report);
        } catch (Exception e) {
            log.error("生成分析报告失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 备份数据库
     */
    @PostMapping("/backup")
    public Result<String> backupDatabase() {
        try {
            String backupFile = dataManageService.backupDatabase();
            return Result.success("数据库备份成功", backupFile);
        } catch (Exception e) {
            log.error("数据库备份失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 恢复数据库
     */
    @PostMapping("/restore")
    public Result<String> restoreDatabase(@RequestParam String backupFile) {
        try {
            dataManageService.restoreDatabase(backupFile);
            return Result.success("数据库恢复成功");
        } catch (Exception e) {
            log.error("数据库恢复失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取备份文件列表
     */
    @GetMapping("/backups")
    public Result<List<Map<String, Object>>> getBackupFiles() {
        try {
            List<Map<String, Object>> files = dataManageService.getBackupFiles();
            return Result.success(files);
        } catch (Exception e) {
            log.error("获取备份文件列表失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 删除备份文件
     */
    @DeleteMapping("/backups/{fileName}")
    public Result<String> deleteBackupFile(@PathVariable String fileName) {
        try {
            dataManageService.deleteBackupFile(fileName);
            return Result.success("备份文件删除成功");
        } catch (Exception e) {
            log.error("删除备份文件失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
}
