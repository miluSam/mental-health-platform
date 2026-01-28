package org.hst.mentalhealth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.dto.*;
import org.hst.mentalhealth.entity.*;
import org.hst.mentalhealth.mapper.*;
import org.hst.mentalhealth.service.MessageService;
import org.hst.mentalhealth.service.StudentAssessmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 学生测评服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StudentAssessmentServiceImpl implements StudentAssessmentService {
    
    private final ScaleMapper scaleMapper;
    private final ScaleDimensionMapper scaleDimensionMapper;
    private final QuestionMapper questionMapper;
    private final AssessmentMapper assessmentMapper;
    private final AssessmentAnswerMapper assessmentAnswerMapper;
    private final GroupAssessmentTaskMapper groupTaskMapper;
    private final GroupAssessmentParticipantMapper groupParticipantMapper;
    private final AssessmentReportMapper reportMapper;
    private final MessageService messageService;
    
    @Override
    public List<ScaleDetailVO> getAvailableScales() {
        LambdaQueryWrapper<Scale> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Scale::getIsPublic, true)
               .eq(Scale::getIsActive, true)
               .orderByAsc(Scale::getCategory)
               .orderByAsc(Scale::getName);
        
        List<Scale> scales = scaleMapper.selectList(wrapper);
        return scales.stream().map(this::convertToScaleDetailVO).collect(Collectors.toList());
    }
    
    @Override
    public ScaleDetailVO getScaleDetail(Long scaleId) {
        Scale scale = scaleMapper.selectById(scaleId);
        if (scale == null) {
            throw new RuntimeException("量表不存在");
        }
        if (!scale.getIsPublic() || !scale.getIsActive()) {
            throw new RuntimeException("该量表暂不可用");
        }
        return convertToScaleDetailVO(scale);
    }
    
    @Override
    @Transactional
    public AssessmentDetailVO startAssessment(Long userId, Long scaleId) {
        // 检查量表是否可用
        Scale scale = scaleMapper.selectById(scaleId);
        if (scale == null || !scale.getIsPublic() || !scale.getIsActive()) {
            throw new RuntimeException("该量表暂不可用");
        }
        
        // 检查是否有进行中的同一量表测评
        LambdaQueryWrapper<Assessment> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(Assessment::getUserId, userId)
                   .eq(Assessment::getScaleId, scaleId)
                   .eq(Assessment::getStatus, Assessment.AssessmentStatus.IN_PROGRESS);
        Assessment existingAssessment = assessmentMapper.selectOne(existWrapper);
        
        if (existingAssessment != null) {
            // 返回已存在的测评，支持断点续答
            return getAssessmentDetail(userId, existingAssessment.getId());
        }
        
        // 创建新测评
        Assessment assessment = new Assessment();
        assessment.setUserId(userId);
        assessment.setScaleId(scaleId);
        assessment.setStatus(Assessment.AssessmentStatus.IN_PROGRESS);
        assessment.setStartTime(LocalDateTime.now());
        assessment.setIsValid(true);
        assessment.setCreatedTime(LocalDateTime.now());
        assessment.setUpdatedTime(LocalDateTime.now());
        
        assessmentMapper.insert(assessment);
        
        log.info("用户 {} 开始测评，量表ID: {}, 测评ID: {}", userId, scaleId, assessment.getId());
        
        return getAssessmentDetail(userId, assessment.getId());
    }
    
    @Override
    public AssessmentDetailVO getAssessmentDetail(Long userId, Long assessmentId) {
        Assessment assessment = assessmentMapper.selectById(assessmentId);
        if (assessment == null) {
            throw new RuntimeException("测评记录不存在");
        }
        if (!assessment.getUserId().equals(userId)) {
            throw new RuntimeException("无权访问该测评");
        }
        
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
        
        // 获取量表信息
        Scale scale = scaleMapper.selectById(assessment.getScaleId());
        if (scale != null) {
            vo.setScaleName(scale.getName());
            vo.setScaleDescription(scale.getDescription());
        }
        
        // 获取题目列表
        LambdaQueryWrapper<Question> questionWrapper = new LambdaQueryWrapper<>();
        questionWrapper.eq(Question::getScaleId, assessment.getScaleId())
                      .orderByAsc(Question::getOrderNum);
        List<Question> questions = questionMapper.selectList(questionWrapper);
        
        vo.setTotalQuestions(questions.size());
        
        // 获取维度信息
        Map<Long, ScaleDimension> dimensionMap = getDimensionMap(assessment.getScaleId());
        
        List<AssessmentDetailVO.QuestionVO> questionVOs = questions.stream().map(q -> {
            AssessmentDetailVO.QuestionVO qvo = new AssessmentDetailVO.QuestionVO();
            qvo.setId(q.getId());
            qvo.setOrderNum(q.getOrderNum());
            qvo.setContent(q.getContent());
            qvo.setQuestionType(q.getQuestionType().name());
            qvo.setOptions(q.getOptions());
            qvo.setDimensionId(q.getDimensionId());
            if (q.getDimensionId() != null && dimensionMap.containsKey(q.getDimensionId())) {
                qvo.setDimensionName(dimensionMap.get(q.getDimensionId()).getName());
            }
            return qvo;
        }).collect(Collectors.toList());
        vo.setQuestions(questionVOs);
        
        // 获取已保存的答案
        List<AssessmentAnswer> savedAnswers = getAssessmentAnswers(assessmentId);
        vo.setAnsweredQuestions(savedAnswers.size());
        
        List<AssessmentDetailVO.AnswerVO> answerVOs = savedAnswers.stream().map(a -> {
            AssessmentDetailVO.AnswerVO avo = new AssessmentDetailVO.AnswerVO();
            avo.setQuestionId(a.getQuestionId());
            avo.setAnswer(a.getAnswer());
            avo.setScore(a.getScore());
            return avo;
        }).collect(Collectors.toList());
        vo.setSavedAnswers(answerVOs);
        
        // 计算进度
        if (vo.getTotalQuestions() > 0) {
            vo.setProgress((double) vo.getAnsweredQuestions() / vo.getTotalQuestions() * 100);
        } else {
            vo.setProgress(0.0);
        }
        
        return vo;
    }
    
    @Override
    @Transactional
    public void saveAnswers(Long userId, SubmitAnswerRequest request) {
        Assessment assessment = assessmentMapper.selectById(request.getAssessmentId());
        if (assessment == null) {
            throw new RuntimeException("测评记录不存在");
        }
        if (!assessment.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作该测评");
        }
        if (assessment.getStatus() != Assessment.AssessmentStatus.IN_PROGRESS) {
            throw new RuntimeException("该测评已结束，无法保存答案");
        }
        
        // 保存答案（使用插入或更新）
        for (SubmitAnswerRequest.AnswerItem item : request.getAnswers()) {
            saveOrUpdateAnswer(request.getAssessmentId(), item);
        }
        
        // 更新测评时间
        assessment.setUpdatedTime(LocalDateTime.now());
        assessmentMapper.updateById(assessment);
        
        log.info("用户 {} 保存测评答案，测评ID: {}", userId, request.getAssessmentId());
    }
    
    @Override
    @Transactional
    public AssessmentDetailVO submitAssessment(Long userId, Long assessmentId) {
        Assessment assessment = assessmentMapper.selectById(assessmentId);
        if (assessment == null) {
            throw new RuntimeException("测评记录不存在");
        }
        if (!assessment.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作该测评");
        }
        if (assessment.getStatus() != Assessment.AssessmentStatus.IN_PROGRESS) {
            throw new RuntimeException("该测评已结束");
        }
        
        // 计算总分
        List<AssessmentAnswer> answers = getAssessmentAnswers(assessmentId);
        int totalScore = answers.stream()
                .mapToInt(a -> a.getScore() != null ? a.getScore() : 0)
                .sum();
        
        // 计算风险等级（简单规则，可根据量表配置调整）
        Assessment.RiskLevel riskLevel = calculateRiskLevel(assessment.getScaleId(), totalScore);
        
        // 更新测评状态
        assessment.setStatus(Assessment.AssessmentStatus.COMPLETED);
        assessment.setCompleteTime(LocalDateTime.now());
        assessment.setTotalScore(BigDecimal.valueOf(totalScore));
        assessment.setRiskLevel(riskLevel);
        assessment.setUpdatedTime(LocalDateTime.now());
        assessmentMapper.updateById(assessment);
        
        // 更新团体测评任务进度
        updateGroupTaskProgress(userId, assessment.getScaleId(), assessmentId);
        
        log.info("用户 {} 提交测评，测评ID: {}, 总分: {}, 风险等级: {}", 
                userId, assessmentId, totalScore, riskLevel);
        
        // 查询或生成报告，并发送通知
        try {
            Scale scale = scaleMapper.selectById(assessment.getScaleId());
            String scaleName = scale != null ? scale.getName() : "测评";
            
            // 查询报告ID（报告会在getAssessmentDetail时自动生成）
            LambdaQueryWrapper<AssessmentReport> reportWrapper = new LambdaQueryWrapper<>();
            reportWrapper.eq(AssessmentReport::getAssessmentId, assessmentId);
            AssessmentReport report = reportMapper.selectOne(reportWrapper);
            
            Long reportId = report != null ? report.getId() : assessmentId;
            
            // 发送报告生成通知
            messageService.sendReportNotification(userId, scaleName, reportId);
            log.info("已发送报告生成通知给用户 {}", userId);
        } catch (Exception e) {
            log.warn("发送报告通知失败: {}", e.getMessage());
            // 不影响主流程
        }
        
        return getAssessmentDetail(userId, assessmentId);
    }
    
    /**
     * 更新团体测评任务进度
     */
    private void updateGroupTaskProgress(Long userId, Long scaleId, Long assessmentId) {
        try {
            log.info("开始更新团体测评任务进度，userId: {}, scaleId: {}, assessmentId: {}", userId, scaleId, assessmentId);
            
            // 查找该用户参与的、使用该量表的、进行中的团体测评任务
            LambdaQueryWrapper<GroupAssessmentTask> taskWrapper = new LambdaQueryWrapper<>();
            taskWrapper.eq(GroupAssessmentTask::getScaleId, scaleId)
                       .eq(GroupAssessmentTask::getStatus, GroupAssessmentTask.TaskStatus.PUBLISHED);
            List<GroupAssessmentTask> tasks = groupTaskMapper.selectList(taskWrapper);
            
            log.info("找到 {} 个匹配的团体测评任务", tasks.size());
            
            for (GroupAssessmentTask task : tasks) {
                log.info("检查任务 ID: {}, 名称: {}", task.getId(), task.getTaskName());
                
                // 查找该用户在此任务中的参与记录
                LambdaQueryWrapper<GroupAssessmentParticipant> participantWrapper = new LambdaQueryWrapper<>();
                participantWrapper.eq(GroupAssessmentParticipant::getTaskId, task.getId())
                                  .eq(GroupAssessmentParticipant::getUserId, userId);
                GroupAssessmentParticipant participant = groupParticipantMapper.selectOne(participantWrapper);
                
                if (participant == null) {
                    log.info("用户 {} 不在任务 {} 的参与者列表中", userId, task.getId());
                    continue;
                }
                
                log.info("找到参与者记录，当前状态: {}", participant.getParticipationStatus());
                
                if (participant.getParticipationStatus() != GroupAssessmentParticipant.ParticipationStatus.COMPLETED) {
                    // 更新参与者状态
                    participant.setParticipationStatus(GroupAssessmentParticipant.ParticipationStatus.COMPLETED);
                    participant.setAssessmentId(assessmentId);
                    participant.setCompletedTime(LocalDateTime.now());
                    groupParticipantMapper.updateById(participant);
                    
                    // 更新任务完成人数
                    LambdaQueryWrapper<GroupAssessmentParticipant> countWrapper = new LambdaQueryWrapper<>();
                    countWrapper.eq(GroupAssessmentParticipant::getTaskId, task.getId())
                                .eq(GroupAssessmentParticipant::getParticipationStatus, 
                                    GroupAssessmentParticipant.ParticipationStatus.COMPLETED);
                    long completedCount = groupParticipantMapper.selectCount(countWrapper);
                    
                    task.setCompletedCount((int) completedCount);
                    task.setUpdatedTime(LocalDateTime.now());
                    groupTaskMapper.updateById(task);
                    
                    log.info("更新团体测评任务进度，任务ID: {}, 完成人数: {}/{}", 
                            task.getId(), completedCount, task.getTotalTarget());
                } else {
                    log.info("参与者已完成，无需更新");
                }
            }
        } catch (Exception e) {
            log.warn("更新团体测评任务进度失败", e);
            // 不影响主流程
        }
    }
    
    @Override
    public List<AssessmentDetailVO> getInProgressAssessments(Long userId) {
        LambdaQueryWrapper<Assessment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Assessment::getUserId, userId)
               .eq(Assessment::getStatus, Assessment.AssessmentStatus.IN_PROGRESS)
               .orderByDesc(Assessment::getStartTime);
        
        List<Assessment> assessments = assessmentMapper.selectList(wrapper);
        return assessments.stream()
                .map(a -> getAssessmentDetail(userId, a.getId()))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<AssessmentDetailVO> getCompletedAssessments(Long userId) {
        LambdaQueryWrapper<Assessment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Assessment::getUserId, userId)
               .eq(Assessment::getStatus, Assessment.AssessmentStatus.COMPLETED)
               .orderByDesc(Assessment::getCompleteTime);
        
        List<Assessment> assessments = assessmentMapper.selectList(wrapper);
        return assessments.stream()
                .map(a -> getAssessmentDetail(userId, a.getId()))
                .collect(Collectors.toList());
    }
    
    // ==================== 私有方法 ====================
    
    private ScaleDetailVO convertToScaleDetailVO(Scale scale) {
        ScaleDetailVO vo = new ScaleDetailVO();
        vo.setId(scale.getId());
        vo.setName(scale.getName());
        vo.setDescription(scale.getDescription());
        vo.setCategory(scale.getCategory() != null ? scale.getCategory().name() : null);
        vo.setEstimatedMinutes(scale.getEstimatedMinutes());
        vo.setInstructions(scale.getInstructions());
        vo.setResultExplanation(scale.getResultExplanation());
        vo.setIsPublic(scale.getIsPublic());
        vo.setIsActive(scale.getIsActive());
        
        // 获取题目数量
        LambdaQueryWrapper<Question> questionWrapper = new LambdaQueryWrapper<>();
        questionWrapper.eq(Question::getScaleId, scale.getId());
        Long count = questionMapper.selectCount(questionWrapper);
        vo.setQuestionCount(count != null ? count.intValue() : 0);
        
        // 获取维度列表
        LambdaQueryWrapper<ScaleDimension> dimWrapper = new LambdaQueryWrapper<>();
        dimWrapper.eq(ScaleDimension::getScaleId, scale.getId())
                 .orderByAsc(ScaleDimension::getOrderNum);
        List<ScaleDimension> dimensions = scaleDimensionMapper.selectList(dimWrapper);
        
        List<ScaleDetailVO.DimensionVO> dimensionVOs = dimensions.stream().map(d -> {
            ScaleDetailVO.DimensionVO dvo = new ScaleDetailVO.DimensionVO();
            dvo.setId(d.getId());
            dvo.setName(d.getName());
            dvo.setDescription(d.getDescription());
            dvo.setMinScore(d.getMinScore());
            dvo.setMaxScore(d.getMaxScore());
            return dvo;
        }).collect(Collectors.toList());
        vo.setDimensions(dimensionVOs);
        
        return vo;
    }
    
    private Map<Long, ScaleDimension> getDimensionMap(Long scaleId) {
        LambdaQueryWrapper<ScaleDimension> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScaleDimension::getScaleId, scaleId);
        List<ScaleDimension> dimensions = scaleDimensionMapper.selectList(wrapper);
        return dimensions.stream().collect(Collectors.toMap(ScaleDimension::getId, d -> d));
    }
    
    private List<AssessmentAnswer> getAssessmentAnswers(Long assessmentId) {
        LambdaQueryWrapper<AssessmentAnswer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AssessmentAnswer::getAssessmentId, assessmentId);
        return assessmentAnswerMapper.selectList(wrapper);
    }
    
    private void saveOrUpdateAnswer(Long assessmentId, SubmitAnswerRequest.AnswerItem item) {
        // 查找是否已存在该题目的答案
        LambdaQueryWrapper<AssessmentAnswer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AssessmentAnswer::getAssessmentId, assessmentId)
               .eq(AssessmentAnswer::getQuestionId, item.getQuestionId());
        AssessmentAnswer existingAnswer = assessmentAnswerMapper.selectOne(wrapper);
        
        if (existingAnswer != null) {
            // 更新答案
            existingAnswer.setAnswer(item.getAnswer());
            existingAnswer.setScore(item.getScore());
            existingAnswer.setCreatedTime(LocalDateTime.now());
            assessmentAnswerMapper.updateById(existingAnswer);
        } else {
            // 新增答案
            AssessmentAnswer answer = new AssessmentAnswer();
            answer.setAssessmentId(assessmentId);
            answer.setQuestionId(item.getQuestionId());
            answer.setAnswer(item.getAnswer());
            answer.setScore(item.getScore());
            answer.setCreatedTime(LocalDateTime.now());
            assessmentAnswerMapper.insert(answer);
        }
        
        log.debug("保存答案: assessmentId={}, questionId={}, answer={}", 
                assessmentId, item.getQuestionId(), item.getAnswer());
    }
    
    private Assessment.RiskLevel calculateRiskLevel(Long scaleId, int totalScore) {
        Scale scale = scaleMapper.selectById(scaleId);
        if (scale == null) {
            return Assessment.RiskLevel.LOW;
        }
        
        // 尝试从量表配置中获取风险阈值
        String riskThresholds = scale.getRiskThreshold();
        if (riskThresholds != null && !riskThresholds.isEmpty()) {
            try {
                // 解析JSON格式的阈值配置 {"low": 5, "medium": 10, "high": 15}
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                java.util.Map<String, Integer> thresholds = mapper.readValue(riskThresholds, 
                    new com.fasterxml.jackson.core.type.TypeReference<java.util.Map<String, Integer>>() {});
                
                Integer lowThreshold = thresholds.get("low");
                Integer mediumThreshold = thresholds.get("medium");
                Integer highThreshold = thresholds.get("high");
                
                if (lowThreshold != null && mediumThreshold != null && highThreshold != null) {
                    if (totalScore >= highThreshold) {
                        return Assessment.RiskLevel.HIGH;
                    } else if (totalScore >= mediumThreshold) {
                        return Assessment.RiskLevel.MEDIUM;
                    } else if (totalScore >= lowThreshold) {
                        return Assessment.RiskLevel.MEDIUM; // 达到low阈值算中风险
                    } else {
                        return Assessment.RiskLevel.LOW;
                    }
                }
            } catch (Exception e) {
                log.warn("解析风险阈值失败: {}, 使用默认规则", e.getMessage());
            }
        }
        
        // 如果没有配置阈值，使用基于百分比的默认规则
        // 计算量表的最高可能分数
        int maxPossibleScore = calculateMaxPossibleScore(scaleId);
        if (maxPossibleScore > 0) {
            double percentage = (double) totalScore / maxPossibleScore * 100;
            if (percentage >= 70) {
                return Assessment.RiskLevel.HIGH;
            } else if (percentage >= 40) {
                return Assessment.RiskLevel.MEDIUM;
            } else {
                return Assessment.RiskLevel.LOW;
            }
        }
        
        // 最后的兜底规则
        return Assessment.RiskLevel.LOW;
    }
    
    /**
     * 计算量表的最高可能分数
     */
    private int calculateMaxPossibleScore(Long scaleId) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Question::getScaleId, scaleId);
        List<Question> questions = questionMapper.selectList(wrapper);
        
        int maxScore = 0;
        for (Question question : questions) {
            String options = question.getOptions();
            if (options != null && !options.isEmpty()) {
                try {
                    com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                    java.util.List<java.util.Map<String, Object>> optionList = mapper.readValue(options,
                        new com.fasterxml.jackson.core.type.TypeReference<java.util.List<java.util.Map<String, Object>>>() {});
                    
                    // 找出该题目选项中的最大分值
                    int maxOptionValue = 0;
                    for (java.util.Map<String, Object> opt : optionList) {
                        Object value = opt.get("value");
                        if (value instanceof Number) {
                            maxOptionValue = Math.max(maxOptionValue, ((Number) value).intValue());
                        }
                    }
                    maxScore += maxOptionValue;
                } catch (Exception e) {
                    // 解析失败，假设每题最高4分
                    maxScore += 4;
                }
            }
        }
        
        return maxScore;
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
}
