package org.hst.mentalhealth.dto;

import lombok.Data;
import org.hst.mentalhealth.entity.SystemConfig;

import jakarta.validation.constraints.NotBlank;

/**
 * 系统配置请求DTO
 */
@Data
public class SystemConfigRequest {
    
    @NotBlank(message = "配置键不能为空")
    private String configKey;
    
    private String configValue;
    
    private SystemConfig.ConfigType configType = SystemConfig.ConfigType.STRING;
    
    private String description;
}
