package org.hst.mentalhealth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 心理测评量表实体类
 */
@Data
@TableName("scales")
public class Scale {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private String code;
    
    private ScaleCategory category;
    
    private String description;
    
    private String instructions;
    
    private String applicablePopulation;
    
    private Integer estimatedMinutes;
    
    private Integer totalQuestions;
    
    private String scoringMethod;
    
    private String interpretationGuide;
    
    private String resultExplanation;
    
    @TableField("risk_thresholds")
    private String riskThreshold;
    
    private Boolean isActive;
    
    private Boolean isPublic;
    
    private Boolean isRecommended;
    
    private Long createdBy;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
    
    public enum ScaleCategory {
        EMOTION, STRESS, INTERPERSONAL, ACADEMIC, PERSONALITY, OTHER
    }
}
