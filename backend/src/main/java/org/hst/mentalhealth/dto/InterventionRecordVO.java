package org.hst.mentalhealth.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 干预记录VO
 */
@Data
public class InterventionRecordVO {
    
    private Long id;
    
    private LocalDateTime interventionTime;
    
    private String type;
    
    private String counselorName;
    
    private Integer duration;
    
    private String topic;
    
    private String summary;
    
    private String status;
}
