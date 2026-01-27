package org.hst.mentalhealth.service;

import org.hst.mentalhealth.dto.SystemConfigRequest;
import org.hst.mentalhealth.entity.SystemConfig;

import java.util.List;
import java.util.Map;

/**
 * 系统配置服务接口
 */
public interface SystemConfigService {
    
    /**
     * 获取所有配置
     */
    List<SystemConfig> getAllConfigs();
    
    /**
     * 获取配置值
     */
    String getConfigValue(String configKey);
    
    /**
     * 获取配置值（带默认值）
     */
    String getConfigValue(String configKey, String defaultValue);
    
    /**
     * 保存配置
     */
    void saveConfig(SystemConfigRequest request);
    
    /**
     * 批量保存配置
     */
    void saveConfigs(List<SystemConfigRequest> requests);
    
    /**
     * 删除配置
     */
    void deleteConfig(String configKey);
    
    /**
     * 获取系统监控信息
     */
    Map<String, Object> getSystemMonitor();
}
