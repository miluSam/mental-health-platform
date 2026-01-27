package org.hst.mentalhealth.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class GroupTaskVO {
    private Long id;
    private String taskName;
    private Long scaleId;
    private String scaleName;
    private String targetType;
    private String targetTypeText;
    private String targetValue;
    private String targetCriteria; // 兼容旧字段
    private LocalDateTime startTime;
    private LocalDateTime deadline;
    private LocalDateTime endTime; // 兼容旧字段
    private String description;
    private String status;
    private String statusText;
    private Integer targetCount;
    private Integer totalTarget; // 兼容旧字段
    private Integer completedCount;
    private Double completionRate;
    private String createdByName;
    private LocalDateTime createdTime;
    private List<ParticipantVO> participants;
    
    @Data
    public static class ParticipantVO {
        private Long id;
        private Long userId;
        private String name;
        private String studentNo;
        private String className;
        private String status;
        private String statusText;
        private LocalDateTime invitedTime;
        private LocalDateTime completedTime;
    }
}
