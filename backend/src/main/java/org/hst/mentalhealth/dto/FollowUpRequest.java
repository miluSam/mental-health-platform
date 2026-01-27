package org.hst.mentalhealth.dto;

import lombok.Data;

/**
 * 跟进记录请求
 */
@Data
public class FollowUpRequest {
    
    private Long focusStudentId;
    private String content;
    private String interventionStatus;
}
