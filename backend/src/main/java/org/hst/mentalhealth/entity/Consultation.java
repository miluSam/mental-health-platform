package org.hst.mentalhealth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 咨询预约实体类
 */
@Data
@TableName("consultations")
public class Consultation {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long studentId;
    
    private Long teacherId;
    
    private Long assessmentId;
    
    private LocalDateTime appointmentTime;
    
    private ConsultationType consultationType;
    
    private ConsultationStatus status;
    
    private String studentDescription;
    
    private String teacherNotes;
    
    private String consultationRecord;
    
    private String interventionPlan;
    
    private Integer satisfactionRating;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
    
    public enum ConsultationType {
        ONLINE, OFFLINE
    }
    
    public enum ConsultationStatus {
        PENDING, CONFIRMED, COMPLETED, CANCELLED
    }
}
