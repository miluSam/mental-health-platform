package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.SystemConfigRequest;
import org.hst.mentalhealth.entity.SystemConfig;
import org.hst.mentalhealth.entity.User;
import org.hst.mentalhealth.mapper.UserMapper;
import org.hst.mentalhealth.service.MessageService;
import org.hst.mentalhealth.service.SystemConfigService;
import org.springframework.web.bind.annotation.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
    private final MessageService messageService;
    private final UserMapper userMapper;
    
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
    
    /**
     * 发布系统公告（广播给所有学生和教师）
     */
    @PostMapping("/broadcast")
    public Result<Map<String, Integer>> broadcastAnnouncement(@RequestBody Map<String, String> request) {
        try {
            String title = request.getOrDefault("title", "系统公告");
            String content = request.get("content");
            String targetRole = request.getOrDefault("targetRole", "ALL"); // ALL, STUDENT, TEACHER
            
            if (content == null || content.trim().isEmpty()) {
                return Result.error(400, "公告内容不能为空", null);
            }
            
            // 查询目标用户
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            if ("STUDENT".equals(targetRole)) {
                wrapper.eq(User::getUserType, User.UserType.STUDENT);
            } else if ("TEACHER".equals(targetRole)) {
                wrapper.eq(User::getUserType, User.UserType.TEACHER);
            } else {
                // ALL - 发送给学生和教师
                wrapper.in(User::getUserType, User.UserType.STUDENT, User.UserType.TEACHER);
            }
            wrapper.eq(User::getStatus, User.UserStatus.ACTIVE);
            
            List<User> users = userMapper.selectList(wrapper);
            int sentCount = 0;
            
            for (User user : users) {
                try {
                    messageService.sendSystemMessage(user.getId(), title, content, "SYSTEM");
                    sentCount++;
                } catch (Exception e) {
                    log.warn("发送公告给用户{}失败: {}", user.getId(), e.getMessage());
                }
            }
            
            log.info("系统公告发布完成，共发送给{}个用户", sentCount);
            return Result.success("公告发布成功", Map.of("sentCount", sentCount));
        } catch (Exception e) {
            log.error("发布系统公告失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
}
