package org.hst.mentalhealth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.dto.*;
import org.hst.mentalhealth.entity.*;
import org.hst.mentalhealth.mapper.*;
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
        
        log.info("用户 {} 提交测评，测评ID: {}, 总分: {}, 风险等级: {}", 
                userId, assessmentId, totalScore, riskLevel);
        
        // 异步生成报告（报告服务会在查询时自动生成，这里不阻塞）
        
        return getAssessmentDetail(userId, assessmentId);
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
            existingAnswer.setUpdatedTime(LocalDateTime.now());
            assessmentAnswerMapper.updateById(existingAnswer);
        } else {
            // 新增答案
            AssessmentAnswer answer = new AssessmentAnswer();
            answer.setAssessmentId(assessmentId);
            answer.setQuestionId(item.getQuestionId());
            answer.setAnswer(item.getAnswer());
            answer.setScore(item.getScore());
            answer.setCreatedTime(LocalDateTime.now());
            answer.setUpdatedTime(LocalDateTime.now());
            assessmentAnswerMapper.insert(answer);
        }
        
        log.debug("保存答案: assessmentId={}, questionId={}, answer={}", 
                assessmentId, item.getQuestionId(), item.getAnswer());
    }
    
    private Assessment.RiskLevel calculateRiskLevel(Long scaleId, int totalScore) {
        // 简单的风险等级计算规则
        // 实际应该根据量表配置的阈值来计算
        Scale scale = scaleMapper.selectById(scaleId);
        if (scale != null && scale.getRiskThreshold() != null) {
            // 假设riskThreshold格式为 "low:30,medium:60,high:100"
            // 这里简化处理
        }
        
        // 默认规则
        if (totalScore <= 30) {
            return Assessment.RiskLevel.LOW;
        } else if (totalScore <= 60) {
            return Assessment.RiskLevel.MEDIUM;
        } else {
            return Assessment.RiskLevel.HIGH;
        }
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
