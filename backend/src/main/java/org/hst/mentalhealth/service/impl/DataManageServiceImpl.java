package org.hst.mentalhealth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.entity.Assessment;
import org.hst.mentalhealth.entity.Student;
import org.hst.mentalhealth.entity.User;
import org.hst.mentalhealth.mapper.AssessmentMapper;
import org.hst.mentalhealth.mapper.StudentMapper;
import org.hst.mentalhealth.mapper.UserMapper;
import org.hst.mentalhealth.service.DataManageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据管理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataManageServiceImpl implements DataManageService {
    
    private final AssessmentMapper assessmentMapper;
    private final StudentMapper studentMapper;
    private final UserMapper userMapper;
    
    @Value("${backup.dir:backups}")
    private String backupDir;
    
    @Value("${backup.mysql-bin-path:}")
    private String mysqlBinPath;
    
    @Value("${spring.datasource.url}")
    private String datasourceUrl;
    
    @Value("${spring.datasource.username}")
    private String dbUsername;
    
    @Value("${spring.datasource.password}")
    private String dbPassword;
    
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
        try {
            // 确保备份目录存在
            Path backupPath = Paths.get(backupDir);
            if (!Files.exists(backupPath)) {
                Files.createDirectories(backupPath);
                log.info("创建备份目录: {}", backupPath.toAbsolutePath());
            }
            
            // 生成备份文件名
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String backupFileName = "backup_" + timestamp + ".sql";
            Path backupFile = backupPath.resolve(backupFileName);
            
            // 从数据库URL中提取数据库名
            String dbName = extractDatabaseName(datasourceUrl);
            String host = extractHost(datasourceUrl);
            String port = extractPort(datasourceUrl);
            
            // 获取mysqldump命令路径
            String mysqldumpCmd = getMysqlCommand("mysqldump");
            
            // 构建mysqldump命令
            List<String> command = new ArrayList<>();
            command.add(mysqldumpCmd);
            command.add("-h" + host);
            command.add("-P" + port);
            command.add("-u" + dbUsername);
            if (dbPassword != null && !dbPassword.isEmpty()) {
                command.add("-p" + dbPassword);
            }
            command.add("--single-transaction");
            command.add("--routines");
            command.add("--triggers");
            command.add("--result-file=" + backupFile.toAbsolutePath());
            command.add(dbName);
            
            log.info("执行数据库备份命令...");
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            Process process = pb.start();
            
            // 读取输出
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }
            
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                log.error("数据库备份失败，退出码: {}, 输出: {}", exitCode, output);
                throw new RuntimeException("数据库备份失败: " + output);
            }
            
            log.info("数据库备份成功: {}", backupFile.toAbsolutePath());
            return backupFileName;
            
        } catch (java.io.IOException e) {
            if (e.getMessage().contains("CreateProcess error=2") || e.getMessage().contains("找不到")) {
                log.error("找不到mysqldump命令，请在application.yml中配置backup.mysql-bin-path为MySQL的bin目录路径");
                throw new RuntimeException("找不到mysqldump命令。请在application.yml中配置 backup.mysql-bin-path 为MySQL的bin目录路径，例如: C:/Program Files/MySQL/MySQL Server 8.0/bin");
            }
            log.error("数据库备份异常: {}", e.getMessage(), e);
            throw new RuntimeException("数据库备份失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("数据库备份异常: {}", e.getMessage(), e);
            throw new RuntimeException("数据库备份失败: " + e.getMessage());
        }
    }
    
    @Override
    public void restoreDatabase(String backupFileName) {
        if (backupFileName == null || backupFileName.isEmpty()) {
            throw new RuntimeException("备份文件名不能为空");
        }
        
        try {
            Path backupFile = Paths.get(backupDir, backupFileName);
            if (!Files.exists(backupFile)) {
                throw new RuntimeException("备份文件不存在: " + backupFileName);
            }
            
            // 从数据库URL中提取数据库名
            String dbName = extractDatabaseName(datasourceUrl);
            String host = extractHost(datasourceUrl);
            String port = extractPort(datasourceUrl);
            
            // 获取mysql命令路径
            String mysqlCmd = getMysqlCommand("mysql");
            
            log.info("执行数据库恢复命令，备份文件: {}", backupFile.toAbsolutePath());
            
            // 构建命令参数列表，添加 --no-defaults 跳过配置文件避免 sql_mode 解析问题
            List<String> command = new ArrayList<>();
            command.add(mysqlCmd);
            command.add("--no-defaults");
            command.add("-h" + host);
            command.add("-P" + port);
            command.add("-u" + dbUsername);
            if (dbPassword != null && !dbPassword.isEmpty()) {
                command.add("-p" + dbPassword);
            }
            command.add(dbName);
            
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectInput(backupFile.toFile());
            Process process = pb.start();
            
            // 读取标准输出和错误输出
            StringBuilder stdout = new StringBuilder();
            StringBuilder stderr = new StringBuilder();
            
            Thread stdoutThread = new Thread(() -> {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        stdout.append(line).append("\n");
                    }
                } catch (Exception e) {
                    stdout.append("读取stdout异常: ").append(e.getMessage());
                }
            });
            
            Thread stderrThread = new Thread(() -> {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        stderr.append(line).append("\n");
                    }
                } catch (Exception e) {
                    stderr.append("读取stderr异常: ").append(e.getMessage());
                }
            });
            
            stdoutThread.start();
            stderrThread.start();
            
            int exitCode = process.waitFor();
            stdoutThread.join(5000);
            stderrThread.join(5000);
            
            if (exitCode != 0) {
                String errorMsg = stderr.length() > 0 ? stderr.toString() : stdout.toString();
                log.error("数据库恢复失败，退出码: {}, stderr: {}, stdout: {}", exitCode, stderr, stdout);
                throw new RuntimeException("数据库恢复失败: " + errorMsg);
            }
            
            log.info("数据库恢复成功: {}", backupFile.toAbsolutePath());
            
        } catch (Exception e) {
            log.error("数据库恢复异常: {}", e.getMessage(), e);
            throw new RuntimeException("数据库恢复失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取MySQL命令的完整路径
     */
    private String getMysqlCommand(String command) {
        if (mysqlBinPath != null && !mysqlBinPath.isEmpty()) {
            // 使用配置的路径
            Path cmdPath = Paths.get(mysqlBinPath, command + ".exe");
            if (Files.exists(cmdPath)) {
                return cmdPath.toString();
            }
            // 尝试不带.exe
            cmdPath = Paths.get(mysqlBinPath, command);
            if (Files.exists(cmdPath)) {
                return cmdPath.toString();
            }
            log.warn("配置的MySQL路径下未找到 {}, 将尝试使用系统PATH", command);
        }
        // 使用系统PATH
        return command;
    }
    
    /**
     * 从JDBC URL中提取数据库名
     * URL格式: jdbc:mysql://localhost:3306/mental_health_db?useUnicode=true...
     */
    private String extractDatabaseName(String url) {
        // 先去掉查询参数
        String cleanUrl = url;
        int queryIndex = url.indexOf("?");
        if (queryIndex != -1) {
            cleanUrl = url.substring(0, queryIndex);
        }
        // 找到最后一个 / 后面的内容就是数据库名
        int lastSlash = cleanUrl.lastIndexOf("/");
        if (lastSlash == -1) {
            throw new RuntimeException("无法从URL中提取数据库名: " + url);
        }
        return cleanUrl.substring(lastSlash + 1);
    }
    
    /**
     * 从JDBC URL中提取主机
     * URL格式: jdbc:mysql://localhost:3306/mental_health_db
     */
    private String extractHost(String url) {
        // 找到 :// 后面的内容
        int protocolEnd = url.indexOf("://");
        if (protocolEnd == -1) {
            throw new RuntimeException("无法从URL中提取主机: " + url);
        }
        int startIndex = protocolEnd + 3;
        // 找到主机后面的 : 或 /
        int colonIndex = url.indexOf(":", startIndex);
        int slashIndex = url.indexOf("/", startIndex);
        
        int endIndex;
        if (colonIndex != -1 && (slashIndex == -1 || colonIndex < slashIndex)) {
            endIndex = colonIndex;
        } else if (slashIndex != -1) {
            endIndex = slashIndex;
        } else {
            throw new RuntimeException("无法从URL中提取主机: " + url);
        }
        return url.substring(startIndex, endIndex);
    }
    
    /**
     * 从JDBC URL中提取端口
     * URL格式: jdbc:mysql://localhost:3306/mental_health_db
     */
    private String extractPort(String url) {
        int protocolEnd = url.indexOf("://");
        if (protocolEnd == -1) {
            return "3306";
        }
        int startIndex = protocolEnd + 3;
        int colonIndex = url.indexOf(":", startIndex);
        if (colonIndex == -1) {
            return "3306"; // 默认MySQL端口
        }
        int slashIndex = url.indexOf("/", colonIndex);
        if (slashIndex == -1) {
            return url.substring(colonIndex + 1);
        }
        return url.substring(colonIndex + 1, slashIndex);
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
    
    @Override
    public List<Map<String, Object>> getBackupFiles() {
        List<Map<String, Object>> result = new ArrayList<>();
        try {
            Path backupPath = Paths.get(backupDir);
            if (!Files.exists(backupPath)) {
                return result;
            }
            
            Files.list(backupPath)
                .filter(p -> p.toString().endsWith(".sql"))
                .sorted((a, b) -> {
                    try {
                        return Files.getLastModifiedTime(b).compareTo(Files.getLastModifiedTime(a));
                    } catch (Exception e) {
                        return 0;
                    }
                })
                .forEach(p -> {
                    try {
                        Map<String, Object> fileInfo = new HashMap<>();
                        fileInfo.put("fileName", p.getFileName().toString());
                        fileInfo.put("size", Files.size(p));
                        fileInfo.put("sizeFormatted", formatFileSize(Files.size(p)));
                        fileInfo.put("lastModified", Files.getLastModifiedTime(p).toInstant().toString());
                        result.add(fileInfo);
                    } catch (Exception e) {
                        log.warn("读取备份文件信息失败: {}", p, e);
                    }
                });
                
        } catch (Exception e) {
            log.error("获取备份文件列表失败: {}", e.getMessage(), e);
        }
        return result;
    }
    
    @Override
    public void deleteBackupFile(String backupFileName) {
        if (backupFileName == null || backupFileName.isEmpty()) {
            throw new RuntimeException("备份文件名不能为空");
        }
        
        // 安全检查：防止路径遍历攻击
        if (backupFileName.contains("..") || backupFileName.contains("/") || backupFileName.contains("\\")) {
            throw new RuntimeException("非法的文件名");
        }
        
        try {
            Path backupFile = Paths.get(backupDir, backupFileName);
            if (!Files.exists(backupFile)) {
                throw new RuntimeException("备份文件不存在: " + backupFileName);
            }
            
            Files.delete(backupFile);
            log.info("删除备份文件成功: {}", backupFileName);
            
        } catch (Exception e) {
            log.error("删除备份文件失败: {}", e.getMessage(), e);
            throw new RuntimeException("删除备份文件失败: " + e.getMessage());
        }
    }
    
    /**
     * 格式化文件大小
     */
    private String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", size / (1024.0 * 1024));
        } else {
            return String.format("%.2f GB", size / (1024.0 * 1024 * 1024));
        }
    }
}
