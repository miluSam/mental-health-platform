package org.hst.mentalhealth.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 团体测评任务VO
 */
@Data
public class GroupTaskVO {
    
    private Long id;
    private String taskName;
    private Long scaleId;
    private String scaleName;
    private String targetType;
    private String targetTypeText;
    private String targetCriteria;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String description;
    private String status;
    private String statusText;
    private Integer totalTarget;
    private Integer completedCount;
    private Double completionRate;
    private String createdByName;
    private LocalDateTime createdTime;
    
    private List<ParticipantVO> participants;
    
    @Data
    public static class ParticipantVO {
        private Long id;
        private Long userId;
        private String studentNo;
        private String name;
        private String className;
        private String status;
        private String statusText;
        private LocalDateTime invitedTime;
        private LocalDateTime completedTime;
    }
}
