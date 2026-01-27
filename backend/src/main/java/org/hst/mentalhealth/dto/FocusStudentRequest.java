package org.hst.mentalhealth.dto;

import lombok.Data;

/**
 * 添加重点关注请求
 */
@Data
public class FocusStudentRequest {
    
    private Long studentId;
    private String focusReason;
    private String riskLevel;
    private String notes;
}
