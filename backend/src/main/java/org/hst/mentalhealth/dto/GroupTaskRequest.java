package org.hst.mentalhealth.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class GroupTaskRequest {
    private String taskName;
    private Long scaleId;
    private String targetType; // ALL, COLLEGE, MAJOR, GRADE, CLASS
    private String targetValue;
    private String targetCriteria; // 兼容旧字段，与targetValue相同
    private LocalDateTime startTime;
    private LocalDateTime deadline;
    private LocalDateTime endTime; // 兼容旧字段，与deadline相同
    private String description;
    
    // 兼容方法
    public String getTargetCriteria() {
        return targetCriteria != null ? targetCriteria : targetValue;
    }
    
    public LocalDateTime getEndTime() {
        return endTime != null ? endTime : deadline;
    }
}
