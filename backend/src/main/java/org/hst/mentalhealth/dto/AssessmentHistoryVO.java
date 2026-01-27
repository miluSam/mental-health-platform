package org.hst.mentalhealth.dto;

import lombok.Data;
import org.hst.mentalhealth.entity.Assessment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 测评历史VO
 */
@Data
public class AssessmentHistoryVO {
    
    private Long id;
    
    private Long scaleId;
    
    private String scaleName;
    
    private String scaleDescription;
    
    private LocalDateTime startTime;
    
    private LocalDateTime completeTime;
    
    private BigDecimal totalScore;
    
    private Assessment.RiskLevel riskLevel;
    
    private String riskLevelText;
    
    private Assessment.AssessmentStatus status;
    
    private String statusText;
}
