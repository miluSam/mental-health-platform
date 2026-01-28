package org.hst.mentalhealth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.common.PageResult;
import org.hst.mentalhealth.dto.*;
import org.hst.mentalhealth.entity.*;
import org.hst.mentalhealth.mapper.*;
import org.hst.mentalhealth.service.MessageService;
import org.hst.mentalhealth.service.TeacherAssessmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TeacherAssessmentServiceImpl implements TeacherAssessmentService {
    
    private final AssessmentMapper assessmentMapper;
    private final ScaleMapper scaleMapper;
    private final StudentMapper studentMapper;
    private final UserMapper userMapper;
    private final GroupAssessmentTaskMapper taskMapper;
    private final GroupAssessmentParticipantMapper participantMapper;
    private final MessageService messageService;
    
    @Override
    public PageResult<AssessmentDetailVO> getPendingAssessments(Long teacherId, Integer page, Integer size) {
        // 获取所有已完成但未审核的测评
        LambdaQueryWrapper<Assessment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Assessment::getStatus, Assessment.AssessmentStatus.COMPLETED)
               .isNull(Assessment::getIsValid)
               .orderByDesc(Assessment::getCompleteTime);
        
        Page<Assessment> pageParam = new Page<>(page, size);
        Page<Assessment> assessmentPage = assessmentMapper.selectPage(pageParam, wrapper);
        
        List<AssessmentDetailVO> voList = assessmentPage.getRecords().stream()
                .map(this::convertToAssessmentVO)
                .collect(Collectors.toList());
        
        return PageResult.of(assessmentPage, voList);
    }
    
    @Override
    @Transactional
    public void validateAssessment(Long teacherId, Long assessmentId, Boolean isValid, String reason) {
        Assessment assessment = assessmentMapper.selectById(assessmentId);
        if (assessment == null) {
            throw new RuntimeException("测评记录不存在");
        }
        
        assessment.setIsValid(isValid);
        assessment.setUpdatedTime(LocalDateTime.now());
        assessmentMapper.updateById(assessment);
        
        log.info("教师 {} 审核测评 {}，结果: {}", teacherId, assessmentId, isValid);
    }
    
    @Override
    @Transactional
    public GroupTaskVO createGroupTask(Long teacherId, GroupTaskRequest request) {
        GroupAssessmentTask task = new GroupAssessmentTask();
        task.setTaskName(request.getTaskName());
        task.setScaleId(request.getScaleId());
        task.setCreatedBy(teacherId);
        task.setTargetType(parseTargetType(request.getTargetType()));
        task.setTargetValue(request.getTargetValue() != null ? request.getTargetValue() : request.getTargetCriteria());
        task.setStartTime(request.getStartTime());
        task.setEndTime(request.getDeadline() != null ? request.getDeadline() : request.getEndTime());
        task.setDescription(request.getDescription());
        task.setStatus(GroupAssessmentTask.TaskStatus.DRAFT);
        task.setTotalTarget(0);
        task.setCompletedCount(0);
        task.setCreatedTime(LocalDateTime.now());
        task.setUpdatedTime(LocalDateTime.now());
        
        taskMapper.insert(task);
        log.info("教师 {} 创建团体测评任务 {}", teacherId, task.getId());
        
        return convertToGroupTaskVO(task);
    }
    
    @Override
    public List<GroupTaskVO> getGroupTasks(Long teacherId, String status) {
        LambdaQueryWrapper<GroupAssessmentTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GroupAssessmentTask::getCreatedBy, teacherId)
               .orderByDesc(GroupAssessmentTask::getCreatedTime);
        
        if (StringUtils.hasText(status) && !"all".equalsIgnoreCase(status)) {
            wrapper.eq(GroupAssessmentTask::getStatus, parseTaskStatus(status));
        }
        
        List<GroupAssessmentTask> tasks = taskMapper.selectList(wrapper);
        return tasks.stream().map(this::convertToGroupTaskVO).collect(Collectors.toList());
    }
    
    @Override
    public GroupTaskVO getGroupTaskDetail(Long teacherId, Long taskId) {
        GroupAssessmentTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        
        GroupTaskVO vo = convertToGroupTaskVO(task);
        
        // 获取参与者列表
        LambdaQueryWrapper<GroupAssessmentParticipant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GroupAssessmentParticipant::getTaskId, taskId);
        List<GroupAssessmentParticipant> participants = participantMapper.selectList(wrapper);
        
        List<GroupTaskVO.ParticipantVO> participantVOs = participants.stream().map(p -> {
            GroupTaskVO.ParticipantVO pvo = new GroupTaskVO.ParticipantVO();
            pvo.setId(p.getId());
            pvo.setUserId(p.getUserId());
            pvo.setStatus(p.getParticipationStatus() != null ? p.getParticipationStatus().name() : null);
            pvo.setStatusText(getParticipationStatusText(p.getParticipationStatus()));
            pvo.setInvitedTime(p.getInvitedTime());
            pvo.setCompletedTime(p.getCompletedTime());
            
            // 获取学生信息
            LambdaQueryWrapper<Student> studentWrapper = new LambdaQueryWrapper<>();
            studentWrapper.eq(Student::getUserId, p.getUserId());
            Student student = studentMapper.selectOne(studentWrapper);
            if (student != null) {
                pvo.setStudentNo(student.getStudentNo());
                pvo.setClassName(student.getGrade() + " " + student.getClassName());
                
                User user = userMapper.selectById(student.getUserId());
                if (user != null) {
                    pvo.setName(user.getRealName());
                }
            }
            
            return pvo;
        }).collect(Collectors.toList());
        
        vo.setParticipants(participantVOs);
        
        return vo;
    }
    
    @Override
    @Transactional
    public void publishGroupTask(Long teacherId, Long taskId) {
        GroupAssessmentTask task = taskMapper.selectById(taskId);
        if (task == null || !task.getCreatedBy().equals(teacherId)) {
            throw new RuntimeException("任务不存在或无权操作");
        }
        
        if (task.getStatus() != GroupAssessmentTask.TaskStatus.DRAFT) {
            throw new RuntimeException("只有草稿状态的任务可以发布");
        }
        
        // 获取量表信息
        Scale scale = scaleMapper.selectById(task.getScaleId());
        String scaleName = scale != null ? scale.getName() : "心理测评";
        
        // 根据目标条件查找学生
        List<Student> targetStudents = findTargetStudents(task);
        
        // 创建参与者记录并发送通知
        for (Student student : targetStudents) {
            GroupAssessmentParticipant participant = new GroupAssessmentParticipant();
            participant.setTaskId(taskId);
            participant.setUserId(student.getUserId());
            participant.setParticipationStatus(GroupAssessmentParticipant.ParticipationStatus.INVITED);
            participant.setInvitedTime(LocalDateTime.now());
            participantMapper.insert(participant);
            
            // 发送测评通知，relatedId 存储 scaleId 用于跳转
            try {
                messageService.sendAssessmentReminder(
                    student.getUserId(), 
                    scaleName + "（" + task.getTaskName() + "）", 
                    task.getScaleId(),
                    task.getEndTime()
                );
            } catch (Exception e) {
                log.warn("发送测评通知失败，学生ID: {}", student.getUserId(), e);
            }
        }
        
        // 更新任务状态
        task.setStatus(GroupAssessmentTask.TaskStatus.PUBLISHED);
        task.setTotalTarget(targetStudents.size());
        task.setUpdatedTime(LocalDateTime.now());
        taskMapper.updateById(task);
        
        log.info("教师 {} 发布团体测评任务 {}，目标人数: {}", teacherId, taskId, targetStudents.size());
    }
    
    @Override
    @Transactional
    public void cancelGroupTask(Long teacherId, Long taskId) {
        GroupAssessmentTask task = taskMapper.selectById(taskId);
        if (task == null || !task.getCreatedBy().equals(teacherId)) {
            throw new RuntimeException("任务不存在或无权操作");
        }
        
        task.setStatus(GroupAssessmentTask.TaskStatus.CANCELLED);
        task.setUpdatedTime(LocalDateTime.now());
        taskMapper.updateById(task);
        
        log.info("教师 {} 取消团体测评任务 {}", teacherId, taskId);
    }
    
    @Override
    public GroupTaskVO getTaskProgress(Long teacherId, Long taskId) {
        GroupAssessmentTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        
        // 统计完成人数
        LambdaQueryWrapper<GroupAssessmentParticipant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GroupAssessmentParticipant::getTaskId, taskId)
               .eq(GroupAssessmentParticipant::getParticipationStatus, 
                   GroupAssessmentParticipant.ParticipationStatus.COMPLETED);
        Long completedCount = participantMapper.selectCount(wrapper);
        
        task.setCompletedCount(completedCount.intValue());
        taskMapper.updateById(task);
        
        return convertToGroupTaskVO(task);
    }
    
    @Override
    @Transactional
    public void createInterventionPlan(Long teacherId, InterventionPlanRequest request) {
        // 这里可以创建干预方案记录
        // 简化实现，实际可以创建专门的干预方案表
        log.info("教师 {} 为学生 {} 创建干预方案", teacherId, request.getStudentId());
    }
    
    @Override
    public AssessmentStatsVO getGroupStats(Long teacherId) {
        AssessmentStatsVO stats = new AssessmentStatsVO();
        
        // 统计总学生数
        Long totalStudents = studentMapper.selectCount(null);
        stats.setTotalParticipants(totalStudents);
        
        // 获取每个学生每个量表的最新测评记录
        List<Assessment> latestAssessments = getLatestAssessmentsPerStudentPerScale();
        
        // 获取每个学生的最高风险等级
        java.util.Map<Long, Assessment.RiskLevel> userHighestRisk = getHighestRiskPerUser(latestAssessments);
        
        // 统计已完成测评的学生数（去重）
        long completedStudentCount = userHighestRisk.size();
        stats.setCompletedCount(completedStudentCount);
        
        // 计算完成率
        if (totalStudents > 0) {
            stats.setCompletionRate((double) completedStudentCount / totalStudents * 100);
        } else {
            stats.setCompletionRate(0.0);
        }
        
        // 统计风险分布（每个学生只按最高风险等级统计一次）
        java.util.Map<String, Long> riskDistribution = new java.util.HashMap<>();
        riskDistribution.put("LOW", userHighestRisk.values().stream()
                .filter(r -> r == Assessment.RiskLevel.LOW).count());
        riskDistribution.put("MEDIUM", userHighestRisk.values().stream()
                .filter(r -> r == Assessment.RiskLevel.MEDIUM).count());
        riskDistribution.put("HIGH", userHighestRisk.values().stream()
                .filter(r -> r == Assessment.RiskLevel.HIGH).count());
        stats.setRiskDistribution(riskDistribution);
        
        // 统计各年级风险分布
        java.util.List<AssessmentStatsVO.GradeStatsVO> gradeStatsList = new java.util.ArrayList<>();
        java.util.List<Student> allStudents = studentMapper.selectList(null);
        java.util.Map<String, java.util.List<Long>> gradeUserIds = new java.util.HashMap<>();
        
        // 按年级分组学生
        for (Student student : allStudents) {
            String grade = student.getGrade();
            if (grade != null && !grade.isEmpty()) {
                gradeUserIds.computeIfAbsent(grade, k -> new java.util.ArrayList<>()).add(student.getUserId());
            }
        }
        
        // 统计每个年级的风险分布（每个学生只按最高风险等级统计一次）
        for (java.util.Map.Entry<String, java.util.List<Long>> entry : gradeUserIds.entrySet()) {
            String grade = entry.getKey();
            java.util.List<Long> userIds = entry.getValue();
            
            AssessmentStatsVO.GradeStatsVO gradeStats = new AssessmentStatsVO.GradeStatsVO();
            gradeStats.setGrade(grade);
            gradeStats.setTotalStudents((long) userIds.size());
            
            // 筛选该年级学生的最高风险等级
            java.util.Map<Long, Assessment.RiskLevel> gradeUserRisk = new java.util.HashMap<>();
            for (Long userId : userIds) {
                if (userHighestRisk.containsKey(userId)) {
                    gradeUserRisk.put(userId, userHighestRisk.get(userId));
                }
            }
            
            java.util.Map<String, Long> gradeRiskDist = new java.util.HashMap<>();
            gradeRiskDist.put("LOW", gradeUserRisk.values().stream()
                    .filter(r -> r == Assessment.RiskLevel.LOW).count());
            gradeRiskDist.put("MEDIUM", gradeUserRisk.values().stream()
                    .filter(r -> r == Assessment.RiskLevel.MEDIUM).count());
            gradeRiskDist.put("HIGH", gradeUserRisk.values().stream()
                    .filter(r -> r == Assessment.RiskLevel.HIGH).count());
            
            gradeStats.setRiskDistribution(gradeRiskDist);
            gradeStatsList.add(gradeStats);
        }
        
        stats.setGradeStats(gradeStatsList);
        
        return stats;
    }
    
    /**
     * 获取每个学生的最高风险等级
     * 如果一个学生做了多个量表，取风险最高的那个
     */
    private java.util.Map<Long, Assessment.RiskLevel> getHighestRiskPerUser(List<Assessment> assessments) {
        java.util.Map<Long, Assessment.RiskLevel> result = new java.util.HashMap<>();
        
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
        java.util.Map<String, Assessment> latestMap = new java.util.LinkedHashMap<>();
        for (Assessment a : allAssessments) {
            String key = a.getUserId() + "_" + a.getScaleId();
            if (!latestMap.containsKey(key)) {
                latestMap.put(key, a);
            }
        }
        
        return new java.util.ArrayList<>(latestMap.values());
    }
    
    // ==================== 私有方法 ====================
    
    private AssessmentDetailVO convertToAssessmentVO(Assessment assessment) {
        AssessmentDetailVO vo = new AssessmentDetailVO();
        vo.setId(assessment.getId());
        vo.setScaleId(assessment.getScaleId());
        vo.setStatus(assessment.getStatus());
        vo.setStatusText(getStatusText(assessment.getStatus()));
        vo.setStartTime(assessment.getStartTime());
        vo.setCompleteTime(assessment.getCompleteTime());
        vo.setTotalScore(assessment.getTotalScore());
        vo.setRiskLevel(assessment.getRiskLevel());
        vo.setRiskLevelText(getRiskLevelText(assessment.getRiskLevel()));
        
        Scale scale = scaleMapper.selectById(assessment.getScaleId());
        if (scale != null) {
            vo.setScaleName(scale.getName());
        }
        
        return vo;
    }
    
    private GroupTaskVO convertToGroupTaskVO(GroupAssessmentTask task) {
        GroupTaskVO vo = new GroupTaskVO();
        vo.setId(task.getId());
        vo.setTaskName(task.getTaskName());
        vo.setScaleId(task.getScaleId());
        vo.setTargetType(task.getTargetType() != null ? task.getTargetType().name() : null);
        vo.setTargetTypeText(getTargetTypeText(task.getTargetType()));
        vo.setTargetValue(task.getTargetValue());
        vo.setTargetCriteria(task.getTargetCriteria() != null ? task.getTargetCriteria() : task.getTargetValue());
        vo.setStartTime(task.getStartTime());
        vo.setDeadline(task.getEndTime());
        vo.setEndTime(task.getEndTime());
        vo.setDescription(task.getDescription());
        vo.setStatus(task.getStatus() != null ? task.getStatus().name() : null);
        vo.setStatusText(getTaskStatusText(task.getStatus()));
        vo.setTargetCount(task.getTotalTarget());
        vo.setTotalTarget(task.getTotalTarget());
        vo.setCompletedCount(task.getCompletedCount());
        vo.setCreatedTime(task.getCreatedTime());
        
        if (task.getTotalTarget() != null && task.getTotalTarget() > 0) {
            vo.setCompletionRate((double) task.getCompletedCount() / task.getTotalTarget() * 100);
        } else {
            vo.setCompletionRate(0.0);
        }
        
        Scale scale = scaleMapper.selectById(task.getScaleId());
        if (scale != null) {
            vo.setScaleName(scale.getName());
        }
        
        User creator = userMapper.selectById(task.getCreatedBy());
        if (creator != null) {
            vo.setCreatedByName(creator.getRealName());
        }
        
        return vo;
    }
    
    private List<Student> findTargetStudents(GroupAssessmentTask task) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        
        if (task.getTargetType() != null && task.getTargetValue() != null) {
            switch (task.getTargetType()) {
                case GRADE:
                    wrapper.eq(Student::getGrade, task.getTargetValue());
                    break;
                case MAJOR:
                    wrapper.eq(Student::getMajor, task.getTargetValue());
                    break;
                case COLLEGE:
                    wrapper.eq(Student::getCollege, task.getTargetValue());
                    break;
                case CLASS:
                    wrapper.eq(Student::getClassName, task.getTargetValue());
                    break;
                case ALL:
                default:
                    // 不添加条件，查询所有学生
                    break;
            }
        }
        
        return studentMapper.selectList(wrapper);
    }
    
    private String getStatusText(Assessment.AssessmentStatus status) {
        if (status == null) return "未知";
        switch (status) {
            case NOT_STARTED: return "未开始";
            case IN_PROGRESS: return "进行中";
            case COMPLETED: return "已完成";
            case EXPIRED: return "已过期";
            default: return "未知";
        }
    }
    
    private String getRiskLevelText(Assessment.RiskLevel level) {
        if (level == null) return "未知";
        switch (level) {
            case LOW: return "低风险";
            case MEDIUM: return "中风险";
            case HIGH: return "高风险";
            default: return "未知";
        }
    }
    
    private String getTargetTypeText(GroupAssessmentTask.TargetType type) {
        if (type == null) return "未知";
        switch (type) {
            case ALL: return "全部学生";
            case GRADE: return "按年级";
            case MAJOR: return "按专业";
            case COLLEGE: return "按学院";
            case CLASS: return "按班级";
            default: return "未知";
        }
    }
    
    private String getTaskStatusText(GroupAssessmentTask.TaskStatus status) {
        if (status == null) return "未知";
        switch (status) {
            case DRAFT: return "草稿";
            case PUBLISHED: return "已发布";
            case COMPLETED: return "已完成";
            case CANCELLED: return "已取消";
            default: return "未知";
        }
    }
    
    private String getParticipationStatusText(GroupAssessmentParticipant.ParticipationStatus status) {
        if (status == null) return "未知";
        switch (status) {
            case INVITED: return "已邀请";
            case STARTED: return "进行中";
            case COMPLETED: return "已完成";
            case SKIPPED: return "已跳过";
            default: return "未知";
        }
    }
    
    private GroupAssessmentTask.TargetType parseTargetType(String type) {
        if (type == null) return GroupAssessmentTask.TargetType.ALL;
        try {
            return GroupAssessmentTask.TargetType.valueOf(type.toUpperCase());
        } catch (Exception e) {
            return GroupAssessmentTask.TargetType.ALL;
        }
    }
    
    private GroupAssessmentTask.TaskStatus parseTaskStatus(String status) {
        if (status == null) return null;
        try {
            return GroupAssessmentTask.TaskStatus.valueOf(status.toUpperCase());
        } catch (Exception e) {
            return null;
        }
    }
}
