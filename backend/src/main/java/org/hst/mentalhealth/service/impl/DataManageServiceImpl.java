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
        
        // 已测评学生数
        LambdaQueryWrapper<Assessment> assessedWrapper = new LambdaQueryWrapper<>();
        assessedWrapper.eq(Assessment::getStatus, Assessment.AssessmentStatus.COMPLETED)
                .select(Assessment::getUserId)
                .groupBy(Assessment::getUserId);
        Long assessedStudents = assessmentMapper.selectCount(assessedWrapper);
        result.put("assessedStudents", assessedStudents);
        
        // 测评覆盖率
        result.put("coverageRate", totalStudents > 0 ? assessedStudents * 100.0 / totalStudents : 0.0);
        
        // 风险等级分布
        Map<String, Long> riskDistribution = new HashMap<>();
        for (Assessment.RiskLevel level : Assessment.RiskLevel.values()) {
            LambdaQueryWrapper<Assessment> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Assessment::getStatus, Assessment.AssessmentStatus.COMPLETED)
                    .eq(Assessment::getRiskLevel, level);
            riskDistribution.put(level.name(), assessmentMapper.selectCount(wrapper));
        }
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
                // 风险分布
                Map<String, Long> riskDist = new HashMap<>();
                for (Assessment.RiskLevel level : Assessment.RiskLevel.values()) {
                    LambdaQueryWrapper<Assessment> wrapper = new LambdaQueryWrapper<>();
                    wrapper.in(Assessment::getUserId, userIds)
                            .eq(Assessment::getStatus, Assessment.AssessmentStatus.COMPLETED)
                            .eq(Assessment::getRiskLevel, level);
                    riskDist.put(level.name(), assessmentMapper.selectCount(wrapper));
                }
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
                Map<String, Long> riskDist = new HashMap<>();
                for (Assessment.RiskLevel level : Assessment.RiskLevel.values()) {
                    LambdaQueryWrapper<Assessment> wrapper = new LambdaQueryWrapper<>();
                    wrapper.in(Assessment::getUserId, userIds)
                            .eq(Assessment::getStatus, Assessment.AssessmentStatus.COMPLETED)
                            .eq(Assessment::getRiskLevel, level);
                    riskDist.put(level.name(), assessmentMapper.selectCount(wrapper));
                }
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
}
