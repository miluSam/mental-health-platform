package org.hst.mentalhealth.dto;

import lombok.Data;

/**
 * 咨询师VO
 */
@Data
public class CounselorVO {
    
    private Long id;
    private Long userId;
    private String name;
    private String teacherNo;
    private String title;
    private String department;
    private String specialization;
    private String consultationAreas;
    private String phone;
    private String email;
}
