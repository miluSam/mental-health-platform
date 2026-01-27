package org.hst.mentalhealth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.dto.AssessmentStatsVO;
import org.hst.mentalhealth.entity.Assessment;
import org.hst.mentalhealth.entity.Scale;
import org.hst.mentalhealth.entity.Student;
import org.hst.mentalhealth.mapper.AssessmentMapper;
import org.hst.mentalhealth.mapper.ScaleMapper;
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
    private final ScaleMapper scaleMapper;
    
    @Override
    public AssessmentStatsVO getAssessmentStats() {
        AssessmentStatsVO stats = new AssessmentStatsVO();
        
        // 获取每个学生每个量表的最新测评记录
        List<Assessment> latestAssessments = getLatestAssessmentsPerStudentPerScale();
        
        // 获取每个学生的最高风险等级
        Map<Long, Assessment.RiskLevel> userHighestRisk = getHighestRiskPerUser(latestAssessments);
        
        // 总参与人数（去重用户数）
        long totalParticipants = userHighestRisk.size();
        stats.setTotalParticipants(totalParticipants);
        
        // 已完成测评数（最新记录数）
        stats.setCompletedCount((long) latestAssessments.size());
        
        // 完成率
        Long totalStudents = studentMapper.selectCount(null);
        if (totalStudents != null && totalStudents > 0) {
            stats.setCompletionRate(totalParticipants * 100.0 / totalStudents);
        } else {
            stats.setCompletionRate(0.0);
        }
        
        // 风险等级分布（每个学生只按最高风险等级统计一次）
        Map<String, Long> riskDistribution = new HashMap<>();
        riskDistribution.put("LOW", userHighestRisk.values().stream()
                .filter(r -> r == Assessment.RiskLevel.LOW).count());
        riskDistribution.put("MEDIUM", userHighestRisk.values().stream()
                .filter(r -> r == Assessment.RiskLevel.MEDIUM).count());
        riskDistribution.put("HIGH", userHighestRisk.values().stream()
                .filter(r -> r == Assessment.RiskLevel.HIGH).count());
        stats.setRiskDistribution(riskDistribution);
        
        // 量表使用频率（基于最新记录）
        Map<Long, Long> scaleCountMap = latestAssessments.stream()
                .collect(Collectors.groupingBy(Assessment::getScaleId, Collectors.counting()));
        long totalUsage = latestAssessments.size();
        List<AssessmentStatsVO.ScaleUsageVO> scaleUsage = scaleCountMap.entrySet().stream().map(entry -> {
            AssessmentStatsVO.ScaleUsageVO vo = new AssessmentStatsVO.ScaleUsageVO();
            Scale scale = scaleMapper.selectById(entry.getKey());
            vo.setScaleName(scale != null ? scale.getName() : "未知量表");
            vo.setCount(entry.getValue());
            vo.setPercentage(totalUsage > 0 ? entry.getValue() * 100.0 / totalUsage : 0.0);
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
            // 获取每个学生每个量表的最新测评记录
            List<Assessment> latestAssessments = getLatestAssessmentsPerStudentPerScale();
            
            // 筛选该年级学生的最新测评记录
            List<Assessment> gradeAssessments = latestAssessments.stream()
                    .filter(a -> userIds.contains(a.getUserId()))
                    .collect(Collectors.toList());
            
            // 获取该年级每个学生的最高风险等级
            Map<Long, Assessment.RiskLevel> gradeUserRisk = getHighestRiskPerUser(gradeAssessments);
            
            // 统计已测评人数（去重用户数）
            long assessedCount = gradeUserRisk.size();
            gradeStats.setAssessedCount(assessedCount);
            gradeStats.setAssessmentRate(totalStudents > 0 ? assessedCount * 100.0 / totalStudents : 0.0);
            
            // 统计风险分布（每个学生只按最高风险等级统计一次）
            Map<String, Long> riskDist = new HashMap<>();
            riskDist.put("LOW", gradeUserRisk.values().stream()
                    .filter(r -> r == Assessment.RiskLevel.LOW).count());
            riskDist.put("MEDIUM", gradeUserRisk.values().stream()
                    .filter(r -> r == Assessment.RiskLevel.MEDIUM).count());
            riskDist.put("HIGH", gradeUserRisk.values().stream()
                    .filter(r -> r == Assessment.RiskLevel.HIGH).count());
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
    
    /**
     * 获取每个学生每个量表的最新测评记录
     */
    private List<Assessment> getLatestAssessmentsPerStudentPerScale() {
        // 查询所有已完成的测评
        LambdaQueryWrapper<Assessment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Assessment::getStatus, Assessment.AssessmentStatus.COMPLETED)
               .orderByDesc(Assessment::getCompleteTime);
        List<Assessment> allAssessments = assessmentMapper.selectList(wrapper);
        
        // 按 userId + scaleId 分组，取每组最新的一条
        Map<String, Assessment> latestMap = new LinkedHashMap<>();
        for (Assessment a : allAssessments) {
            String key = a.getUserId() + "_" + a.getScaleId();
            if (!latestMap.containsKey(key)) {
                latestMap.put(key, a);
            }
        }
        
        return new ArrayList<>(latestMap.values());
    }
    
    /**
     * 获取每个学生的最高风险等级
     * 如果一个学生做了多个量表，取风险最高的那个
     */
    private Map<Long, Assessment.RiskLevel> getHighestRiskPerUser(List<Assessment> assessments) {
        Map<Long, Assessment.RiskLevel> result = new HashMap<>();
        
        for (Assessment a : assessments) {
            Long userId = a.getUserId();
            Assessment.RiskLevel currentRisk = a.getRiskLevel();
            
            if (currentRisk == null) continue;
            
            Assessment.RiskLevel existingRisk = result.get(userId);
            if (existingRisk == null || getRiskPriority(currentRisk) > getRiskPriority(existingRisk)) {
                result.put(userId, currentRisk);
            }
        }
        
        return result;
    }
    
    /**
     * 获取风险等级优先级（用于比较）
     */
    private int getRiskPriority(Assessment.RiskLevel level) {
        if (level == null) return 0;
        switch (level) {
            case LOW: return 1;
            case MEDIUM: return 2;
            case HIGH: return 3;
            default: return 0;
        }
    }
}
