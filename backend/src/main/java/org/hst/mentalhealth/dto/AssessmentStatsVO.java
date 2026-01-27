package org.hst.mentalhealth.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 测评统计视图对象
 */
@Data
public class AssessmentStatsVO {
    private Long totalParticipants;
    private Long completedCount;
    private Double completionRate;
    
    private Map<String, Long> riskDistribution;
    private List<ScaleUsageVO> scaleUsage;
    private List<GradeStatsVO> gradeStats;
    private List<MonthlyTrendVO> monthlyTrend;
    
    @Data
    public static class ScaleUsageVO {
        private String scaleName;
        private Long count;
        private Double percentage;
    }
    
    @Data
    public static class GradeStatsVO {
        private String grade;
        private Long totalStudents;
        private Long assessedCount;
        private Double assessmentRate;
        private Map<String, Long> riskDistribution;
    }
    
    @Data
    public static class MonthlyTrendVO {
        private String month;
        private Long assessmentCount;
        private Double averageScore;
    }
}
