package org.hst.mentalhealth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.dto.SystemConfigRequest;
import org.hst.mentalhealth.entity.SystemConfig;
import org.hst.mentalhealth.mapper.SystemConfigMapper;
import org.hst.mentalhealth.service.SystemConfigService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.RuntimeMXBean;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统配置服务实现
 */
@Service
@RequiredArgsConstructor
public class SystemConfigServiceImpl implements SystemConfigService {
    
    private final SystemConfigMapper configMapper;
    
    @Override
    public List<SystemConfig> getAllConfigs() {
        return configMapper.selectList(new LambdaQueryWrapper<SystemConfig>()
                .orderByAsc(SystemConfig::getConfigKey));
    }
    
    @Override
    public String getConfigValue(String configKey) {
        return getConfigValue(configKey, null);
    }
    
    @Override
    public String getConfigValue(String configKey, String defaultValue) {
        SystemConfig config = configMapper.selectOne(
                new LambdaQueryWrapper<SystemConfig>().eq(SystemConfig::getConfigKey, configKey));
        return config != null ? config.getConfigValue() : defaultValue;
    }
    
    @Override
    @Transactional
    public void saveConfig(SystemConfigRequest request) {
        SystemConfig config = configMapper.selectOne(
                new LambdaQueryWrapper<SystemConfig>().eq(SystemConfig::getConfigKey, request.getConfigKey()));
        
        if (config == null) {
            config = new SystemConfig();
            config.setConfigKey(request.getConfigKey());
            config.setConfigValue(request.getConfigValue());
            config.setConfigType(request.getConfigType());
            config.setDescription(request.getDescription());
            config.setIsSystem(false);
            configMapper.insert(config);
        } else {
            config.setConfigValue(request.getConfigValue());
            config.setConfigType(request.getConfigType());
            config.setDescription(request.getDescription());
            configMapper.updateById(config);
        }
    }
    
    @Override
    @Transactional
    public void saveConfigs(List<SystemConfigRequest> requests) {
        for (SystemConfigRequest request : requests) {
            saveConfig(request);
        }
    }
    
    @Override
    public void deleteConfig(String configKey) {
        SystemConfig config = configMapper.selectOne(
                new LambdaQueryWrapper<SystemConfig>().eq(SystemConfig::getConfigKey, configKey));
        if (config != null && Boolean.TRUE.equals(config.getIsSystem())) {
            throw new RuntimeException("系统配置不允许删除");
        }
        configMapper.delete(new LambdaQueryWrapper<SystemConfig>().eq(SystemConfig::getConfigKey, configKey));
    }
    
    @Override
    public Map<String, Object> getSystemMonitor() {
        Map<String, Object> monitor = new HashMap<>();
        
        // JVM内存信息
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        Map<String, Object> memory = new HashMap<>();
        memory.put("heapUsed", memoryBean.getHeapMemoryUsage().getUsed() / 1024 / 1024);
        memory.put("heapMax", memoryBean.getHeapMemoryUsage().getMax() / 1024 / 1024);
        memory.put("nonHeapUsed", memoryBean.getNonHeapMemoryUsage().getUsed() / 1024 / 1024);
        monitor.put("memory", memory);
        
        // 运行时信息
        RuntimeMXBean runtimeBean = ManagementFactory.getRuntimeMXBean();
        Map<String, Object> runtime = new HashMap<>();
        runtime.put("uptime", runtimeBean.getUptime() / 1000 / 60); // 分钟
        runtime.put("startTime", runtimeBean.getStartTime());
        runtime.put("vmName", runtimeBean.getVmName());
        runtime.put("vmVersion", runtimeBean.getVmVersion());
        monitor.put("runtime", runtime);
        
        // 系统信息
        Map<String, Object> system = new HashMap<>();
        system.put("processors", Runtime.getRuntime().availableProcessors());
        system.put("osName", System.getProperty("os.name"));
        system.put("osVersion", System.getProperty("os.version"));
        system.put("javaVersion", System.getProperty("java.version"));
        monitor.put("system", system);
        
        return monitor;
    }
}
