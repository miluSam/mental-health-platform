package org.hst.mentalhealth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 测评记录实体类
 */
@Data
@TableName("assessments")
public class Assessment {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private Long scaleId;
    
    private AssessmentStatus status;
    
    private LocalDateTime startTime;
    
    private LocalDateTime completeTime;
    
    private BigDecimal totalScore;
    
    private RiskLevel riskLevel;
    
    private Boolean isValid;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
    
    public enum AssessmentStatus {
        NOT_STARTED, IN_PROGRESS, COMPLETED, EXPIRED
    }
    
    public enum RiskLevel {
        LOW, MEDIUM, HIGH
    }
}
