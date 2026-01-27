package org.hst.mentalhealth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 测评报告实体类
 */
@Data
@TableName("assessment_reports")
public class AssessmentReport {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long assessmentId;
    
    private String dimensionScores;
    
    private String overallEvaluation;
    
    private String riskAnalysis;
    
    private String suggestions;
    
    private String resources;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime generatedTime;
}
