package org.hst.mentalhealth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.dto.AssessmentStatsVO;
import org.hst.mentalhealth.entity.Assessment;
import org.hst.mentalhealth.entity.Student;
import org.hst.mentalhealth.mapper.AssessmentMapper;
import org.hst.mentalhealth.mapper.StudentMapper;
import org.hst.mentalhealth.service.AssessmentAdminService;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 测评管理服务实现（管理员）
 */
@Service
@RequiredArgsConstructor
public class AssessmentAdminServiceImpl implements AssessmentAdminService {
    
    private final AssessmentMapper assessmentMapper;
    private final StudentMapper studentMapper;
    
    @Override
    public AssessmentStatsVO getAssessmentStats() {
        AssessmentStatsVO stats = new AssessmentStatsVO();
        
        // 总参与人数
        Long totalParticipants = countTotalParticipants();
        stats.setTotalParticipants(totalParticipants != null ? totalParticipants : 0L);
        
        // 已完成测评数
        Long completedCount = countCompletedAssessments();
        stats.setCompletedCount(completedCount != null ? completedCount : 0L);
        
        // 完成率
        if (stats.getTotalParticipants() > 0) {
            stats.setCompletionRate(stats.getCompletedCount() * 100.0 / stats.getTotalParticipants());
        } else {
            stats.setCompletionRate(0.0);
        }
        
        // 风险等级分布
        Map<String, Long> riskDistribution = new HashMap<>();
        List<Map<String, Object>> riskData = assessmentMapper.countByRiskLevel();
        for (Map<String, Object> item : riskData) {
            String level = item.get("riskLevel") != null ? item.get("riskLevel").toString() : "UNKNOWN";
            Long count = item.get("count") != null ? ((Number) item.get("count")).longValue() : 0L;
            riskDistribution.put(level, count);
        }
        stats.setRiskDistribution(riskDistribution);
        
        // 量表使用频率
        List<Map<String, Object>> scaleData = assessmentMapper.countByScale();
        long totalUsage = scaleData.stream()
                .mapToLong(m -> ((Number) m.get("count")).longValue())
                .sum();
        List<AssessmentStatsVO.ScaleUsageVO> scaleUsage = scaleData.stream().map(m -> {
            AssessmentStatsVO.ScaleUsageVO vo = new AssessmentStatsVO.ScaleUsageVO();
            vo.setScaleName((String) m.get("scaleName"));
            vo.setCount(((Number) m.get("count")).longValue());
            vo.setPercentage(totalUsage > 0 ? vo.getCount() * 100.0 / totalUsage : 0.0);
            return vo;
        }).collect(Collectors.toList());
        stats.setScaleUsage(scaleUsage);
        
        return stats;
    }
    
    @Override
    public AssessmentStatsVO.GradeStatsVO getRiskDistributionByGrade(String grade) {
        AssessmentStatsVO.GradeStatsVO gradeStats = new AssessmentStatsVO.GradeStatsVO();
        gradeStats.setGrade(grade);
        
        // 获取该年级学生数
        LambdaQueryWrapper<Student> studentWrapper = new LambdaQueryWrapper<>();
        studentWrapper.eq(Student::getGrade, grade);
        Long totalStudents = studentMapper.selectCount(studentWrapper);
        gradeStats.setTotalStudents(totalStudents);
        
        // 获取该年级学生的用户ID列表
        List<Student> students = studentMapper.selectList(studentWrapper);
        List<Long> userIds = students.stream().map(Student::getUserId).collect(Collectors.toList());
        
        if (!userIds.isEmpty()) {
            // 统计已测评人数
            LambdaQueryWrapper<Assessment> assessWrapper = new LambdaQueryWrapper<>();
            assessWrapper.in(Assessment::getUserId, userIds)
                    .eq(Assessment::getStatus, Assessment.AssessmentStatus.COMPLETED);
            Long assessedCount = assessmentMapper.selectCount(assessWrapper);
            gradeStats.setAssessedCount(assessedCount);
            gradeStats.setAssessmentRate(totalStudents > 0 ? assessedCount * 100.0 / totalStudents : 0.0);
            
            // 统计风险分布
            Map<String, Long> riskDist = new HashMap<>();
            for (Assessment.RiskLevel level : Assessment.RiskLevel.values()) {
                LambdaQueryWrapper<Assessment> riskWrapper = new LambdaQueryWrapper<>();
                riskWrapper.in(Assessment::getUserId, userIds)
                        .eq(Assessment::getStatus, Assessment.AssessmentStatus.COMPLETED)
                        .eq(Assessment::getRiskLevel, level);
                riskDist.put(level.name(), assessmentMapper.selectCount(riskWrapper));
            }
            gradeStats.setRiskDistribution(riskDist);
        } else {
            gradeStats.setAssessedCount(0L);
            gradeStats.setAssessmentRate(0.0);
            gradeStats.setRiskDistribution(new HashMap<>());
        }
        
        return gradeStats;
    }
    
    @Override
    public Long countTotalParticipants() {
        // 统计不同用户数量
        LambdaQueryWrapper<Assessment> wrapper = new LambdaQueryWrapper<>();
        List<Assessment> assessments = assessmentMapper.selectList(wrapper);
        if (assessments == null || assessments.isEmpty()) {
            return 0L;
        }
        return assessments.stream()
                .map(Assessment::getUserId)
                .distinct()
                .count();
    }
    
    @Override
    public Long countCompletedAssessments() {
        LambdaQueryWrapper<Assessment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Assessment::getStatus, Assessment.AssessmentStatus.COMPLETED);
        return assessmentMapper.selectCount(wrapper);
    }
    
    @Override
    public void handleAbnormalAssessment(Long assessmentId, String reason) {
        Assessment assessment = assessmentMapper.selectById(assessmentId);
        if (assessment == null) {
            throw new RuntimeException("测评记录不存在");
        }
        assessment.setIsValid(false);
        assessmentMapper.updateById(assessment);
    }
}
