package org.hst.mentalhealth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 团体测评参与者实体类
 */
@Data
@TableName("group_assessment_participants")
public class GroupAssessmentParticipant {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long taskId;
    
    private Long userId;
    
    private Long assessmentId;
    
    private ParticipationStatus participationStatus;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime invitedTime;
    
    private LocalDateTime completedTime;
    
    public enum ParticipationStatus {
        INVITED, STARTED, COMPLETED, SKIPPED
    }
}
