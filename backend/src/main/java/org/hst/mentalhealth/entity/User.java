package org.hst.mentalhealth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体类
 */
@Data
@TableName("users")
public class User {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String username;
    
    private String password;
    
    @TableField("real_name")
    private String realName;
    
    @TableField("user_type")
    private UserType userType;
    
    private String email;
    
    private String phone;
    
    private UserStatus status = UserStatus.ACTIVE;
    
    @TableField("last_login_time")
    private LocalDateTime lastLoginTime;
    
    @TableField(value = "created_time", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    @TableField(value = "updated_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
    
    /**
     * 用户类型枚举
     */
    public enum UserType {
        STUDENT, TEACHER, ADMIN
    }
    
    /**
     * 用户状态枚举
     */
    public enum UserStatus {
        ACTIVE, INACTIVE, LOCKED
    }
}