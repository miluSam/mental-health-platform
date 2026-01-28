package org.hst.mentalhealth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 心理咨询师认证申请实体类
 */
@Data
@TableName("counselor_certifications")
public class CounselorCertification {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long teacherId;
    
    private Long userId;
    
    private CertificationType certificationType;
    
    private String certificateName;
    
    private String certificateNo;
    
    private String issuingAuthority;
    
    private LocalDate issueDate;
    
    private LocalDate expiryDate;
    
    private String certificateImage;
    
    private String idCardFront;
    
    private String idCardBack;
    
    private String additionalMaterials;
    
    private String applicationReason;
    
    private CertificationStatus status;
    
    private Long reviewerId;
    
    private LocalDateTime reviewTime;
    
    private String reviewComment;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
    
    public enum CertificationType {
        COUNSELOR,      // 心理咨询师认证
        QUALIFICATION   // 教师资质认证
    }
    
    public enum CertificationStatus {
        PENDING,   // 待审核
        APPROVED,  // 已通过
        REJECTED   // 已拒绝
    }
}
