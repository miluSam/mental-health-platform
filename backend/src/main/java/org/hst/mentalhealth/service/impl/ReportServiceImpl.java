package org.hst.mentalhealth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.dto.ReportVO;
import org.hst.mentalhealth.entity.*;
import org.hst.mentalhealth.mapper.*;
import org.hst.mentalhealth.service.ReportService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 报告服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {
    
    private final AssessmentMapper assessmentMapper;
    private final AssessmentReportMapper reportMapper;
    private final AssessmentAnswerMapper answerMapper;
    private final ScaleMapper scaleMapper;
    private final ScaleDimensionMapper dimensionMapper;
    private final QuestionMapper questionMapper;
    private final ObjectMapper objectMapper;
    
    @Override
    public ReportVO getReportByAssessmentId(Long userId, Long assessmentId) {
        // 验证测评归属
        Assessment assessment = assessmentMapper.selectById(assessmentId);
        if (assessment == null) {
            throw new RuntimeException("测评记录不存在");
        }
        if (!assessment.getUserId().equals(userId)) {
            throw new RuntimeException("无权访问该报告");
        }
        if (assessment.getStatus() != Assessment.AssessmentStatus.COMPLETED) {
            throw new RuntimeException("测评尚未完成，无法查看报告");
        }
        
        // 查找报告
        LambdaQueryWrapper<AssessmentReport> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AssessmentReport::getAssessmentId, assessmentId);
        AssessmentReport report = reportMapper.selectOne(wrapper);
        
        if (report == null) {
            // 如果报告不存在，自动生成
            return generateReport(assessmentId);
        }
        
        return convertToReportVO(report, assessment);
    }
    
    @Override
    public List<ReportVO> getUserReports(Long userId) {
        // 获取用户所有已完成的测评
        LambdaQueryWrapper<Assessment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Assessment::getUserId, userId)
               .eq(Assessment::getStatus, Assessment.AssessmentStatus.COMPLETED)
               .orderByDesc(Assessment::getCompleteTime);
        
        List<Assessment> assessments = assessmentMapper.selectList(wrapper);
        
        return assessments.stream()
                .map(a -> {
                    try {
                        return getReportByAssessmentId(userId, a.getId());
                    } catch (Exception e) {
                        log.warn("获取报告失败: assessmentId={}, error={}", a.getId(), e.getMessage());
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<ReportVO> getUserReportsByRiskLevel(Long userId, String riskLevel) {
        List<ReportVO> allReports = getUserReports(userId);
        
        if (riskLevel == null || riskLevel.isEmpty() || "all".equalsIgnoreCase(riskLevel)) {
            return allReports;
        }
        
        return allReports.stream()
                .filter(r -> riskLevel.equalsIgnoreCase(r.getRiskLevel()))
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public ReportVO generateReport(Long assessmentId) {
        Assessment assessment = assessmentMapper.selectById(assessmentId);
        if (assessment == null) {
            throw new RuntimeException("测评记录不存在");
        }
        
        Scale scale = scaleMapper.selectById(assessment.getScaleId());
        if (scale == null) {
            throw new RuntimeException("量表不存在");
        }
        
        // 获取答案
        List<AssessmentAnswer> answers = getAssessmentAnswers(assessmentId);
        
        // 获取维度
        List<ScaleDimension> dimensions = getScaleDimensions(assessment.getScaleId());
        
        // 获取题目
        Map<Long, Question> questionMap = getQuestionMap(assessment.getScaleId());
        
        // 计算维度得分
        List<ReportVO.DimensionScoreVO> dimensionScores = calculateDimensionScores(
                answers, dimensions, questionMap);
        
        // 生成总体评估
        String overallEvaluation = generateOverallEvaluation(assessment, dimensionScores);
        
        // 生成风险分析
        String riskAnalysis = generateRiskAnalysis(assessment.getRiskLevel(), dimensionScores);
        
        // 生成改善建议
        String suggestions = generateSuggestions(assessment.getRiskLevel(), dimensionScores);
        
        // 生成资源推荐
        List<ReportVO.ResourceVO> resources = generateResources(assessment.getRiskLevel());
        
        // 保存或更新报告
        LambdaQueryWrapper<AssessmentReport> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(AssessmentReport::getAssessmentId, assessmentId);
        AssessmentReport existingReport = reportMapper.selectOne(existWrapper);
        
        AssessmentReport report;
        if (existingReport != null) {
            report = existingReport;
        } else {
            report = new AssessmentReport();
            report.setAssessmentId(assessmentId);
        }
        
        try {
            report.setDimensionScores(objectMapper.writeValueAsString(dimensionScores));
            report.setResources(objectMapper.writeValueAsString(resources));
        } catch (Exception e) {
            log.error("序列化报告数据失败", e);
        }
        report.setOverallEvaluation(overallEvaluation);
        report.setRiskAnalysis(riskAnalysis);
        report.setSuggestions(suggestions);
        report.setGeneratedTime(LocalDateTime.now());
        
        if (existingReport != null) {
            reportMapper.updateById(report);
        } else {
            reportMapper.insert(report);
        }
        
        log.info("生成测评报告: assessmentId={}, reportId={}", assessmentId, report.getId());
        
        return convertToReportVO(report, assessment);
    }
    
    // ==================== 私有方法 ====================
    
    private ReportVO convertToReportVO(AssessmentReport report, Assessment assessment) {
        ReportVO vo = new ReportVO();
        vo.setId(report.getId());
        vo.setAssessmentId(assessment.getId());
        vo.setScaleId(assessment.getScaleId());
        vo.setCompleteTime(assessment.getCompleteTime());
        vo.setGeneratedTime(report.getGeneratedTime());
        vo.setTotalScore(assessment.getTotalScore());
        vo.setRiskLevel(assessment.getRiskLevel() != null ? assessment.getRiskLevel().name() : null);
        vo.setRiskLevelText(getRiskLevelText(assessment.getRiskLevel()));
        vo.setOverallEvaluation(report.getOverallEvaluation());
        vo.setRiskAnalysis(report.getRiskAnalysis());
        vo.setSuggestions(report.getSuggestions());
        
        // 获取量表信息
        Scale scale = scaleMapper.selectById(assessment.getScaleId());
        if (scale != null) {
            vo.setScaleName(scale.getName());
            vo.setScaleCategory(scale.getCategory() != null ? scale.getCategory().name() : null);
        }
        
        // 解析维度得分
        if (report.getDimensionScores() != null) {
            try {
                List<ReportVO.DimensionScoreVO> scores = objectMapper.readValue(
                        report.getDimensionScores(),
                        new TypeReference<List<ReportVO.DimensionScoreVO>>() {});
                vo.setDimensionScores(scores);
            } catch (Exception e) {
                log.warn("解析维度得分失败", e);
                vo.setDimensionScores(new ArrayList<>());
            }
        }
        
        // 解析资源推荐
        if (report.getResources() != null) {
            try {
                List<ReportVO.ResourceVO> resources = objectMapper.readValue(
                        report.getResources(),
                        new TypeReference<List<ReportVO.ResourceVO>>() {});
                vo.setResources(resources);
            } catch (Exception e) {
                log.warn("解析资源推荐失败", e);
                vo.setResources(new ArrayList<>());
            }
        }
        
        // 判断是否有干预建议
        vo.setHasIntervention(assessment.getRiskLevel() != null && 
                assessment.getRiskLevel() != Assessment.RiskLevel.LOW);
        
        return vo;
    }
    
    private List<AssessmentAnswer> getAssessmentAnswers(Long assessmentId) {
        LambdaQueryWrapper<AssessmentAnswer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AssessmentAnswer::getAssessmentId, assessmentId);
        return answerMapper.selectList(wrapper);
    }
    
    private List<ScaleDimension> getScaleDimensions(Long scaleId) {
        LambdaQueryWrapper<ScaleDimension> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScaleDimension::getScaleId, scaleId)
               .orderByAsc(ScaleDimension::getOrderNum);
        return dimensionMapper.selectList(wrapper);
    }
    
    private Map<Long, Question> getQuestionMap(Long scaleId) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Question::getScaleId, scaleId);
        List<Question> questions = questionMapper.selectList(wrapper);
        return questions.stream().collect(Collectors.toMap(Question::getId, q -> q));
    }
    
    private List<ReportVO.DimensionScoreVO> calculateDimensionScores(
            List<AssessmentAnswer> answers,
            List<ScaleDimension> dimensions,
            Map<Long, Question> questionMap) {
        
        // 按维度分组答案
        Map<Long, List<AssessmentAnswer>> answersByDimension = answers.stream()
                .filter(a -> questionMap.containsKey(a.getQuestionId()))
                .collect(Collectors.groupingBy(a -> {
                    Question q = questionMap.get(a.getQuestionId());
                    return q.getDimensionId() != null ? q.getDimensionId() : 0L;
                }));
        
        // 按维度分组题目，计算每个维度的实际最高分
        Map<Long, Integer> dimensionMaxScores = new HashMap<>();
        for (Question q : questionMap.values()) {
            Long dimId = q.getDimensionId() != null ? q.getDimensionId() : 0L;
            int questionMaxScore = getQuestionMaxScore(q);
            dimensionMaxScores.merge(dimId, questionMaxScore, Integer::sum);
        }
        
        return dimensions.stream().map(dim -> {
            ReportVO.DimensionScoreVO scoreVO = new ReportVO.DimensionScoreVO();
            scoreVO.setDimensionId(dim.getId());
            scoreVO.setDimensionName(dim.getName());
            scoreVO.setDescription(dim.getDescription());
            scoreVO.setMinScore(dim.getMinScore());
            scoreVO.setMaxScore(dim.getMaxScore());
            
            // 计算该维度得分
            List<AssessmentAnswer> dimAnswers = answersByDimension.getOrDefault(dim.getId(), new ArrayList<>());
            int totalScore = dimAnswers.stream()
                    .mapToInt(a -> a.getScore() != null ? a.getScore() : 0)
                    .sum();
            scoreVO.setScore(totalScore);
            
            // 计算百分比 - 使用实际题目计算的最高分
            int actualMaxScore = dimensionMaxScores.getOrDefault(dim.getId(), 0);
            int maxScore = actualMaxScore > 0 ? actualMaxScore : (dim.getMaxScore() != null ? dim.getMaxScore() : 100);
            int minScore = dim.getMinScore() != null ? dim.getMinScore() : 0;
            int range = maxScore - minScore;
            if (range > 0) {
                scoreVO.setPercentage((double) (totalScore - minScore) / range * 100);
            } else {
                scoreVO.setPercentage(0.0);
            }
            
            // 判断等级
            String level = calculateDimensionLevel(scoreVO.getPercentage());
            scoreVO.setLevel(level);
            scoreVO.setLevelText(getDimensionLevelText(level));
            
            return scoreVO;
        }).collect(Collectors.toList());
    }
    
    /**
     * 获取单个题目的最高分
     */
    private int getQuestionMaxScore(Question question) {
        String options = question.getOptions();
        if (options != null && !options.isEmpty()) {
            try {
                List<Map<String, Object>> optionList = objectMapper.readValue(options,
                    new TypeReference<List<Map<String, Object>>>() {});
                
                int maxOptionValue = 0;
                for (Map<String, Object> opt : optionList) {
                    Object value = opt.get("value");
                    if (value instanceof Number) {
                        maxOptionValue = Math.max(maxOptionValue, ((Number) value).intValue());
                    }
                }
                return maxOptionValue;
            } catch (Exception e) {
                // 解析失败，假设每题最高3分
                return 3;
            }
        }
        return 3; // 默认每题最高3分
    }
    
    private String calculateDimensionLevel(Double percentage) {
        if (percentage == null) return "normal";
        // 与整体风险等级判断标准保持一致
        // 心理健康量表：分数越高表示问题越严重
        if (percentage >= 70) return "warning";    // 70%以上需重视（对应高风险）
        if (percentage >= 40) return "attention";  // 40%-70%需关注（对应中风险）
        return "good";                              // 40%以下良好（对应低风险）
    }
    
    private String getDimensionLevelText(String level) {
        switch (level) {
            case "good": return "良好";
            case "normal": return "正常";
            case "attention": return "需关注";
            case "warning": return "需重视";
            default: return "未知";
        }
    }
    
    private String generateOverallEvaluation(Assessment assessment, 
            List<ReportVO.DimensionScoreVO> dimensionScores) {
        StringBuilder sb = new StringBuilder();
        
        Assessment.RiskLevel riskLevel = assessment.getRiskLevel();
        if (riskLevel == Assessment.RiskLevel.LOW) {
            sb.append("根据本次测评结果，您的整体心理健康状况良好。");
            sb.append("各项指标均在正常范围内，表明您目前的心理状态较为稳定。");
            sb.append("建议继续保持良好的生活习惯和积极的心态。");
        } else if (riskLevel == Assessment.RiskLevel.MEDIUM) {
            sb.append("根据本次测评结果，您的心理健康状况存在一定的关注点。");
            sb.append("部分指标显示您可能正在经历一些心理压力或情绪波动。");
            sb.append("建议您关注自身情绪变化，适当调整生活节奏，必要时可寻求专业帮助。");
        } else if (riskLevel == Assessment.RiskLevel.HIGH) {
            sb.append("根据本次测评结果，您的心理健康状况需要重点关注。");
            sb.append("多项指标显示您可能正在经历较大的心理压力或情绪困扰。");
            sb.append("强烈建议您尽快与学校心理咨询师联系，获取专业的心理支持和帮助。");
        }
        
        return sb.toString();
    }
    
    private String generateRiskAnalysis(Assessment.RiskLevel riskLevel,
            List<ReportVO.DimensionScoreVO> dimensionScores) {
        StringBuilder sb = new StringBuilder();
        
        // 首先根据整体风险等级给出分析
        if (riskLevel == Assessment.RiskLevel.HIGH) {
            sb.append("本次测评结果显示您的心理健康状况需要重点关注。");
            sb.append("测评总分较高，表明您可能正在经历较大的心理压力或情绪困扰。\n\n");
        } else if (riskLevel == Assessment.RiskLevel.MEDIUM) {
            sb.append("本次测评结果显示您的心理健康状况存在一定的关注点。");
            sb.append("测评总分处于中等水平，建议关注自身情绪变化。\n\n");
        }
        
        // 找出需要关注的维度
        List<ReportVO.DimensionScoreVO> attentionDimensions = dimensionScores.stream()
                .filter(d -> "attention".equals(d.getLevel()) || "warning".equals(d.getLevel()))
                .collect(Collectors.toList());
        
        if (!attentionDimensions.isEmpty()) {
            sb.append("以下维度需要特别关注：\n");
            for (ReportVO.DimensionScoreVO dim : attentionDimensions) {
                sb.append("• ").append(dim.getDimensionName())
                  .append("：得分").append(dim.getScore())
                  .append("，").append(dim.getLevelText())
                  .append("\n");
            }
        } else if (riskLevel == Assessment.RiskLevel.LOW) {
            sb.append("本次测评未发现明显的风险因素，各项指标均在正常范围内。");
        } else if (dimensionScores.isEmpty()) {
            // 没有维度数据但有风险等级
            sb.append("建议结合专业心理咨询师的评估，进一步了解您的心理健康状况。");
        }
        
        return sb.toString();
    }
    
    private String generateSuggestions(Assessment.RiskLevel riskLevel,
            List<ReportVO.DimensionScoreVO> dimensionScores) {
        StringBuilder sb = new StringBuilder();
        
        sb.append("基于您的测评结果，我们为您提供以下建议：\n\n");
        
        if (riskLevel == Assessment.RiskLevel.LOW) {
            sb.append("1. 保持规律作息，确保充足睡眠\n");
            sb.append("2. 坚持适度运动，如散步、跑步、瑜伽等\n");
            sb.append("3. 培养兴趣爱好，丰富课余生活\n");
            sb.append("4. 保持良好的社交关系，与朋友家人保持联系\n");
            sb.append("5. 学习压力管理技巧，如深呼吸、冥想等\n");
        } else if (riskLevel == Assessment.RiskLevel.MEDIUM) {
            sb.append("1. 关注自身情绪变化，及时识别负面情绪\n");
            sb.append("2. 学习情绪调节方法，如写日记、倾诉等\n");
            sb.append("3. 适当减轻学业压力，合理安排时间\n");
            sb.append("4. 增加户外活动和社交互动\n");
            sb.append("5. 如情绪持续低落，建议预约心理咨询\n");
            sb.append("6. 可以尝试学校提供的心理健康讲座和团体辅导\n");
        } else if (riskLevel == Assessment.RiskLevel.HIGH) {
            sb.append("1. 【重要】建议尽快预约学校心理咨询师进行面谈\n");
            sb.append("2. 告知信任的家人或朋友您目前的状态\n");
            sb.append("3. 避免独处，保持与他人的联系\n");
            sb.append("4. 暂时减少学业压力，以身心健康为首要\n");
            sb.append("5. 如有紧急情况，请拨打心理援助热线\n");
            sb.append("6. 学校心理咨询中心会主动与您联系，请保持电话畅通\n");
        }
        
        return sb.toString();
    }
    
    private List<ReportVO.ResourceVO> generateResources(Assessment.RiskLevel riskLevel) {
        List<ReportVO.ResourceVO> resources = new ArrayList<>();
        
        // 通用资源
        ReportVO.ResourceVO r1 = new ReportVO.ResourceVO();
        r1.setTitle("心理健康自助手册");
        r1.setType("document");
        r1.setDescription("包含常见心理问题的自我调节方法");
        resources.add(r1);
        
        ReportVO.ResourceVO r2 = new ReportVO.ResourceVO();
        r2.setTitle("放松训练音频");
        r2.setType("audio");
        r2.setDescription("专业的放松训练指导音频，帮助缓解压力");
        resources.add(r2);
        
        ReportVO.ResourceVO r3 = new ReportVO.ResourceVO();
        r3.setTitle("正念冥想入门");
        r3.setType("video");
        r3.setDescription("学习正念冥想的基础技巧");
        resources.add(r3);
        
        if (riskLevel == Assessment.RiskLevel.MEDIUM || riskLevel == Assessment.RiskLevel.HIGH) {
            ReportVO.ResourceVO r4 = new ReportVO.ResourceVO();
            r4.setTitle("心理咨询预约");
            r4.setType("service");
            r4.setDescription("预约学校心理咨询师进行一对一咨询");
            resources.add(r4);
            
            ReportVO.ResourceVO r5 = new ReportVO.ResourceVO();
            r5.setTitle("心理援助热线");
            r5.setType("hotline");
            r5.setDescription("24小时心理援助热线：400-161-9995");
            resources.add(r5);
        }
        
        return resources;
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
