package org.hst.mentalhealth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 学生信息实体类
 */
@Data
@TableName("students")
public class Student {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private String studentNo;
    
    private String gender;
    
    private String grade;
    
    private String major;
    
    private String college;
    
    private String className;
    
    private String emergencyContact;
    
    private String emergencyPhone;
    
    private String emergencyRelation;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
}
