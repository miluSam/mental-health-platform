package org.hst.mentalhealth.dto;

import lombok.Data;

/**
 * 咨询记录请求
 */
@Data
public class ConsultationRecordRequest {
    
    private Long consultationId;
    private String consultationRecord;
    private String interventionPlan;
    private String teacherNotes;
}
