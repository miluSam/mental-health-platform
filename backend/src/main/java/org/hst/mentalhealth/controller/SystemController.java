package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.SystemConfigRequest;
import org.hst.mentalhealth.entity.SystemConfig;
import org.hst.mentalhealth.service.SystemConfigService;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 系统管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin/system")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class SystemController {
    
    private final SystemConfigService systemConfigService;
    
    /**
     * 获取所有系统配置
     */
    @GetMapping("/configs")
    public Result<List<SystemConfig>> getAllConfigs() {
        try {
            List<SystemConfig> configs = systemConfigService.getAllConfigs();
            return Result.success(configs);
        } catch (Exception e) {
            log.error("获取系统配置失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取指定配置值
     */
    @GetMapping("/configs/{configKey}")
    public Result<String> getConfigValue(@PathVariable String configKey) {
        try {
            String value = systemConfigService.getConfigValue(configKey);
            return Result.success(value);
        } catch (Exception e) {
            log.error("获取配置值失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 保存配置
     */
    @PostMapping("/configs")
    public Result<String> saveConfig(@Valid @RequestBody SystemConfigRequest request) {
        try {
            systemConfigService.saveConfig(request);
            return Result.success("配置保存成功");
        } catch (Exception e) {
            log.error("保存配置失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 批量保存配置
     */
    @PostMapping("/configs/batch")
    public Result<String> saveConfigs(@Valid @RequestBody List<SystemConfigRequest> requests) {
        try {
            systemConfigService.saveConfigs(requests);
            return Result.success("配置批量保存成功");
        } catch (Exception e) {
            log.error("批量保存配置失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 删除配置
     */
    @DeleteMapping("/configs/{configKey}")
    public Result<String> deleteConfig(@PathVariable String configKey) {
        try {
            systemConfigService.deleteConfig(configKey);
            return Result.success("配置删除成功");
        } catch (Exception e) {
            log.error("删除配置失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取系统监控信息
     */
    @GetMapping("/monitor")
    public Result<Map<String, Object>> getSystemMonitor() {
        try {
            Map<String, Object> monitor = systemConfigService.getSystemMonitor();
            return Result.success(monitor);
        } catch (Exception e) {
            log.error("获取系统监控信息失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
}
