package org.hst.mentalhealth.dto;

import lombok.Data;
import org.hst.mentalhealth.entity.CounselorCertification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class CertificationDTO {
    
    /**
     * 认证申请请求
     */
    @Data
    public static class ApplyRequest {
        private String certificationType;  // COUNSELOR 或 QUALIFICATION
        private String certificateName;
        private String certificateNo;
        private String issuingAuthority;
        private LocalDate issueDate;
        private LocalDate expiryDate;
        private String certificateImage;   // 证书照片URL
        private String idCardFront;        // 身份证正面
        private String idCardBack;         // 身份证背面
        private List<String> additionalMaterials;  // 其他材料
        private String applicationReason;  // 申请说明
    }
    
    /**
     * 审核请求
     */
    @Data
    public static class ReviewRequest {
        private Long certificationId;
        private Boolean approved;
        private String reviewComment;
    }
    
    /**
     * 认证申请查询请求
     */
    @Data
    public static class QueryRequest {
        private Integer page = 1;
        private Integer size = 10;
        private String status;             // PENDING, APPROVED, REJECTED
        private String certificationType;  // COUNSELOR, QUALIFICATION
        private String keyword;            // 搜索关键词
    }
    
    /**
     * 认证申请VO
     */
    @Data
    public static class CertificationVO {
        private Long id;
        private Long teacherId;
        private Long userId;
        private String teacherNo;
        private String teacherName;
        private String department;
        private String certificationType;
        private String certificationTypeText;
        private String certificateName;
        private String certificateNo;
        private String issuingAuthority;
        private LocalDate issueDate;
        private LocalDate expiryDate;
        private String certificateImage;
        private String idCardFront;
        private String idCardBack;
        private List<String> additionalMaterials;
        private String applicationReason;
        private String status;
        private String statusText;
        private Long reviewerId;
        private String reviewerName;
        private LocalDateTime reviewTime;
        private String reviewComment;
        private LocalDateTime createdTime;
        
        public static String getStatusText(CounselorCertification.CertificationStatus status) {
            if (status == null) return "";
            switch (status) {
                case PENDING: return "待审核";
                case APPROVED: return "已通过";
                case REJECTED: return "已拒绝";
                default: return "";
            }
        }
        
        public static String getCertificationTypeText(CounselorCertification.CertificationType type) {
            if (type == null) return "";
            switch (type) {
                case COUNSELOR: return "心理咨询师认证";
                case QUALIFICATION: return "教师资质认证";
                default: return "";
            }
        }
    }
}
