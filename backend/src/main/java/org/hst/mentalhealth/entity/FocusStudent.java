package org.hst.mentalhealth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 重点关注学生实体类
 */
@Data
@TableName("focus_students")
public class FocusStudent {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long teacherId;
    
    private Long studentId;
    
    private String focusReason;
    
    private RiskLevel riskLevel;
    
    private InterventionStatus interventionStatus;
    
    private String notes;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
    
    public enum RiskLevel {
        LOW, MEDIUM, HIGH
    }
    
    public enum InterventionStatus {
        NONE, PLANNED, IN_PROGRESS, COMPLETED
    }
}
