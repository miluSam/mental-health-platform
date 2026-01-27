package org.hst.mentalhealth.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 团体测评任务请求
 */
@Data
public class GroupTaskRequest {
    
    private String taskName;
    private Long scaleId;
    private String targetType;
    private String targetCriteria;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String description;
}
