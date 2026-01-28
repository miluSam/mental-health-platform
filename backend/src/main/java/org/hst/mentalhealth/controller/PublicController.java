package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.entity.SystemConfig;
import org.hst.mentalhealth.service.SystemConfigService;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 公开接口控制器（无需认证）
 */
@Slf4j
@RestController
@RequestMapping("/public")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class PublicController {
    
    private final SystemConfigService systemConfigService;
    
    // 允许公开访问的配置键
    private static final List<String> PUBLIC_CONFIG_KEYS = Arrays.asList(
        "site_name_zh",
        "site_name_en", 
        "copyright"
    );
    
    /**
     * 获取公开的系统配置（站点名称、版权信息等）
     */
    @GetMapping("/system/configs")
    public Result<List<SystemConfig>> getPublicConfigs() {
        try {
            List<SystemConfig> allConfigs = systemConfigService.getAllConfigs();
            // 只返回公开的配置
            List<SystemConfig> publicConfigs = allConfigs.stream()
                .filter(c -> PUBLIC_CONFIG_KEYS.contains(c.getConfigKey()))
                .collect(Collectors.toList());
            return Result.success(publicConfigs);
        } catch (Exception e) {
            log.error("获取公开系统配置失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
}
