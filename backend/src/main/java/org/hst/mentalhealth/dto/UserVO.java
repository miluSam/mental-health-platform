package org.hst.mentalhealth.dto;

import lombok.Data;
import org.hst.mentalhealth.entity.User;

import java.time.LocalDateTime;

/**
 * 用户视图对象
 */
@Data
public class UserVO {
    private Long id;
    private String username;
    private String realName;
    private User.UserType userType;
    private String email;
    private String phone;
    private User.UserStatus status;
    private LocalDateTime lastLoginTime;
    private LocalDateTime createdTime;
    
    // 学生信息
    private String studentNo;
    private String grade;
    private String major;
    private String college;
    private String className;
    
    // 教师信息
    private String teacherNo;
    private String title;
    private String department;
    private Boolean isCounselor;
}
