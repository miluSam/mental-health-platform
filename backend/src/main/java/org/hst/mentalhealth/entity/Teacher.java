package org.hst.mentalhealth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 教师信息实体类
 */
@Data
@TableName("teachers")
public class Teacher {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private String teacherNo;
    
    private String title;
    
    private String department;
    
    private String specialization;
    
    private String consultationAreas;
    
    private Boolean isCounselor;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
}
