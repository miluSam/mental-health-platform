package org.hst.mentalhealth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.entity.Assessment;
import org.hst.mentalhealth.entity.Student;
import org.hst.mentalhealth.entity.User;
import org.hst.mentalhealth.mapper.AssessmentMapper;
import org.hst.mentalhealth.mapper.StudentMapper;
import org.hst.mentalhealth.mapper.UserMapper;
import org.hst.mentalhealth.service.DataManageService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据管理服务实现
 */
@Service
@RequiredArgsConstructor
public class DataManageServiceImpl implements DataManageService {
    
    private final AssessmentMapper assessmentMapper;
    private final StudentMapper studentMapper;
    private final UserMapper userMapper;
    
    @Override
    public Map<String, Object> getOverallMentalHealthStatus() {
        Map<String, Object> result = new HashMap<>();
        
        // 总学生数
        Long totalStudents = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUserType, User.UserType.STUDENT));
        result.put("totalStudents", totalStudents);
        
        // 获取每个学生每个量表的最新测评记录
        List<Assessment> latestAssessments = getLatestAssessmentsPerStudentPerScale();
        
        // 获取每个学生的最高风险等级
        Map<Long, Assessment.RiskLevel> userHighestRisk = getHighestRiskPerUser(latestAssessments);
        
        // 已测评学生数
        Long assessedStudents = (long) userHighestRisk.size();
        result.put("assessedStudents", assessedStudents);
        
        // 测评覆盖率
        result.put("coverageRate", totalStudents > 0 ? assessedStudents * 100.0 / totalStudents : 0.0);
        
        // 风险等级分布（每个学生只按最高风险等级统计一次）
        Map<String, Long> riskDistribution = new HashMap<>();
        riskDistribution.put("LOW", userHighestRisk.values().stream()
                .filter(r -> r == Assessment.RiskLevel.LOW).count());
        riskDistribution.put("MEDIUM", userHighestRisk.values().stream()
                .filter(r -> r == Assessment.RiskLevel.MEDIUM).count());
        riskDistribution.put("HIGH", userHighestRisk.values().stream()
                .filter(r -> r == Assessment.RiskLevel.HIGH).count());
        result.put("riskDistribution", riskDistribution);
        
        // 高风险学生数
        result.put("highRiskCount", riskDistribution.getOrDefault("HIGH", 0L));
        
        return result;
    }
    
    @Override
    public Map<String, Object> getRiskDistributionByGrade() {
        Map<String, Object> result = new HashMap<>();
        
        // 获取所有年级
        List<Student> students = studentMapper.selectList(null);
        Set<String> grades = students.stream()
                .map(Student::getGrade)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        
        // 获取每个学生每个量表的最新测评记录
        List<Assessment> latestAssessments = getLatestAssessmentsPerStudentPerScale();
        
        // 获取每个学生的最高风险等级
        Map<Long, Assessment.RiskLevel> userHighestRisk = getHighestRiskPerUser(latestAssessments);
        
        List<Map<String, Object>> gradeStats = new ArrayList<>();
        for (String grade : grades) {
            Map<String, Object> gradeStat = new HashMap<>();
            gradeStat.put("grade", grade);
            
            // 该年级学生
            List<Long> userIds = students.stream()
                    .filter(s -> grade.equals(s.getGrade()))
                    .map(Student::getUserId)
                    .collect(Collectors.toList());
            gradeStat.put("totalStudents", userIds.size());
            
            if (!userIds.isEmpty()) {
                // 筛选该年级学生的最高风险等级
                Map<Long, Assessment.RiskLevel> gradeUserRisk = new HashMap<>();
                for (Long userId : userIds) {
                    if (userHighestRisk.containsKey(userId)) {
                        gradeUserRisk.put(userId, userHighestRisk.get(userId));
                    }
                }
                
                // 风险分布（每个学生只按最高风险等级统计一次）
                Map<String, Long> riskDist = new HashMap<>();
                riskDist.put("LOW", gradeUserRisk.values().stream()
                        .filter(r -> r == Assessment.RiskLevel.LOW).count());
                riskDist.put("MEDIUM", gradeUserRisk.values().stream()
                        .filter(r -> r == Assessment.RiskLevel.MEDIUM).count());
                riskDist.put("HIGH", gradeUserRisk.values().stream()
                        .filter(r -> r == Assessment.RiskLevel.HIGH).count());
                gradeStat.put("riskDistribution", riskDist);
            }
            
            gradeStats.add(gradeStat);
        }
        
        result.put("gradeStats", gradeStats);
        return result;
    }
    
    @Override
    public Map<String, Object> getRiskDistributionByMajor() {
        Map<String, Object> result = new HashMap<>();
        
        // 获取所有专业
        List<Student> students = studentMapper.selectList(null);
        Set<String> majors = students.stream()
                .map(Student::getMajor)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        
        // 获取每个学生每个量表的最新测评记录
        List<Assessment> latestAssessments = getLatestAssessmentsPerStudentPerScale();
        
        // 获取每个学生的最高风险等级
        Map<Long, Assessment.RiskLevel> userHighestRisk = getHighestRiskPerUser(latestAssessments);
        
        List<Map<String, Object>> majorStats = new ArrayList<>();
        for (String major : majors) {
            Map<String, Object> majorStat = new HashMap<>();
            majorStat.put("major", major);
            
            List<Long> userIds = students.stream()
                    .filter(s -> major.equals(s.getMajor()))
                    .map(Student::getUserId)
                    .collect(Collectors.toList());
            majorStat.put("totalStudents", userIds.size());
            
            if (!userIds.isEmpty()) {
                // 筛选该专业学生的最高风险等级
                Map<Long, Assessment.RiskLevel> majorUserRisk = new HashMap<>();
                for (Long userId : userIds) {
                    if (userHighestRisk.containsKey(userId)) {
                        majorUserRisk.put(userId, userHighestRisk.get(userId));
                    }
                }
                
                // 风险分布（每个学生只按最高风险等级统计一次）
                Map<String, Long> riskDist = new HashMap<>();
                riskDist.put("LOW", majorUserRisk.values().stream()
                        .filter(r -> r == Assessment.RiskLevel.LOW).count());
                riskDist.put("MEDIUM", majorUserRisk.values().stream()
                        .filter(r -> r == Assessment.RiskLevel.MEDIUM).count());
                riskDist.put("HIGH", majorUserRisk.values().stream()
                        .filter(r -> r == Assessment.RiskLevel.HIGH).count());
                majorStat.put("riskDistribution", riskDist);
            }
            
            majorStats.add(majorStat);
        }
        
        result.put("majorStats", majorStats);
        return result;
    }
    
    @Override
    public Map<String, Object> getYearlyTrend(Integer year) {
        Map<String, Object> result = new HashMap<>();
        
        List<Map<String, Object>> monthlyData = new ArrayList<>();
        for (int month = 1; month <= 12; month++) {
            Map<String, Object> monthData = new HashMap<>();
            monthData.put("month", String.format("%d-%02d", year, month));
            
            LocalDateTime startOfMonth = LocalDateTime.of(year, month, 1, 0, 0);
            LocalDateTime endOfMonth = startOfMonth.plusMonths(1).minusSeconds(1);
            
            LambdaQueryWrapper<Assessment> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Assessment::getStatus, Assessment.AssessmentStatus.COMPLETED)
                    .ge(Assessment::getCompleteTime, startOfMonth)
                    .le(Assessment::getCompleteTime, endOfMonth);
            
            Long count = assessmentMapper.selectCount(wrapper);
            monthData.put("assessmentCount", count);
            
            monthlyData.add(monthData);
        }
        
        result.put("year", year);
        result.put("monthlyTrend", monthlyData);
        return result;
    }
    
    @Override
    public Map<String, Object> generateSchoolReport() {
        Map<String, Object> report = new HashMap<>();
        
        report.put("generatedTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        report.put("overallStatus", getOverallMentalHealthStatus());
        report.put("gradeDistribution", getRiskDistributionByGrade());
        report.put("majorDistribution", getRiskDistributionByMajor());
        report.put("yearlyTrend", getYearlyTrend(LocalDateTime.now().getYear()));
        
        return report;
    }
    
    @Override
    public String backupDatabase() {
        // 实际项目中应该调用数据库备份命令或使用专业备份工具
        String backupFileName = "backup_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".sql";
        // 这里只是模拟，实际需要执行mysqldump等命令
        return backupFileName;
    }
    
    @Override
    public void restoreDatabase(String backupFile) {
        // 实际项目中应该调用数据库恢复命令
        // 这里只是模拟
        if (backupFile == null || backupFile.isEmpty()) {
            throw new RuntimeException("备份文件不能为空");
        }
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
