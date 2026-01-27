package org.hst.mentalhealth.dto;

import lombok.Data;

/**
 * 咨询统计VO
 */
@Data
public class ConsultationStatsVO {
    
    private Integer totalConsultations;
    private Integer pendingCount;
    private Integer confirmedCount;
    private Integer completedCount;
    private Integer cancelledCount;
    private Double avgRating;
    private Integer thisMonthCount;
    private Integer thisWeekCount;
}
