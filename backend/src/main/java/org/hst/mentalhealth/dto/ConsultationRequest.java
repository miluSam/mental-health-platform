package org.hst.mentalhealth.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 咨询预约请求
 */
@Data
public class ConsultationRequest {
    
    private Long teacherId;
    private LocalDateTime appointmentTime;
    private String consultationType;
    private String description;
    private Long assessmentId;
}
