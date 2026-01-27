package org.hst.mentalhealth.dto;

import lombok.Data;

/**
 * 干预方案请求
 */
@Data
public class InterventionPlanRequest {
    
    private Long studentId;
    private Long assessmentId;
    private String planContent;
    private String goals;
    private String methods;
    private String schedule;
    private String notes;
}
