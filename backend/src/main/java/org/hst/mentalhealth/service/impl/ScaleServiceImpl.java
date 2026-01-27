package org.hst.mentalhealth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.common.PageResult;
import org.hst.mentalhealth.dto.ScaleRequest;
import org.hst.mentalhealth.dto.ScaleVO;
import org.hst.mentalhealth.entity.Question;
import org.hst.mentalhealth.entity.Scale;
import org.hst.mentalhealth.entity.ScaleDimension;
import org.hst.mentalhealth.entity.User;
import org.hst.mentalhealth.mapper.QuestionMapper;
import org.hst.mentalhealth.mapper.ScaleDimensionMapper;
import org.hst.mentalhealth.mapper.ScaleMapper;
import org.hst.mentalhealth.mapper.UserMapper;
import org.hst.mentalhealth.service.ScaleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 量表管理服务实现
 */
@Service
@RequiredArgsConstructor
public class ScaleServiceImpl implements ScaleService {
    
    private final ScaleMapper scaleMapper;
    private final ScaleDimensionMapper dimensionMapper;
    private final QuestionMapper questionMapper;
    private final UserMapper userMapper;
    
    @Override
    public PageResult<ScaleVO> getScaleList(Integer page, Integer size, Scale.ScaleCategory category,
                                             Boolean isPublic, Boolean isActive, String keyword) {
        Page<Scale> pageParam = new Page<>(page, size);
        
        LambdaQueryWrapper<Scale> wrapper = new LambdaQueryWrapper<>();
        if (category != null) {
            wrapper.eq(Scale::getCategory, category);
        }
        if (isPublic != null) {
            wrapper.eq(Scale::getIsPublic, isPublic);
        }
        if (isActive != null) {
            wrapper.eq(Scale::getIsActive, isActive);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Scale::getName, keyword)
                    .or().like(Scale::getCode, keyword)
                    .or().like(Scale::getDescription, keyword));
        }
        wrapper.orderByDesc(Scale::getCreatedTime);
        
        Page<Scale> scalePage = scaleMapper.selectPage(pageParam, wrapper);
        List<ScaleVO> voList = scalePage.getRecords().stream()
                .map(this::convertToSimpleVO)
                .collect(Collectors.toList());
        
        return PageResult.of(scalePage, voList);
    }
    
    @Override
    public ScaleVO getScaleDetail(Long scaleId) {
        Scale scale = scaleMapper.selectById(scaleId);
        if (scale == null) {
            throw new RuntimeException("量表不存在");
        }
        return convertToDetailVO(scale);
    }
    
    @Override
    @Transactional
    public Long createScale(ScaleRequest request, Long createdBy) {
        // 检查编码是否重复
        LambdaQueryWrapper<Scale> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Scale::getCode, request.getCode());
        if (scaleMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("量表编码已存在");
        }
        
        // 创建量表
        Scale scale = new Scale();
        scale.setName(request.getName());
        scale.setCode(request.getCode());
        scale.setCategory(request.getCategory());
        scale.setDescription(request.getDescription());
        scale.setInstructions(request.getInstruction());
        scale.setApplicablePopulation(request.getApplicablePopulation());
        scale.setEstimatedMinutes(request.getEstimatedTime());
        scale.setScoringMethod(request.getScoringMethod());
        scale.setInterpretationGuide(request.getInterpretationGuide());
        scale.setRiskThreshold(request.getRiskThresholds());
        scale.setIsActive(request.getIsActive());
        scale.setIsPublic(request.getIsPublic());
        scale.setCreatedBy(createdBy);
        scale.setTotalQuestions(request.getQuestions() != null ? request.getQuestions().size() : 0);
        
        scaleMapper.insert(scale);
        Long scaleId = scale.getId();
        
        // 创建维度
        if (request.getDimensions() != null) {
            Map<String, Long> dimensionCodeMap = new java.util.HashMap<>();
            for (ScaleRequest.DimensionRequest dimReq : request.getDimensions()) {
                ScaleDimension dimension = new ScaleDimension();
                dimension.setScaleId(scaleId);
                dimension.setName(dimReq.getName());
                dimension.setCode(dimReq.getCode());
                dimension.setDescription(dimReq.getDescription());
                dimension.setWeight(dimReq.getWeight() != null ? BigDecimal.valueOf(dimReq.getWeight()) : BigDecimal.ONE);
                dimension.setOrderNum(dimReq.getSortOrder());
                dimensionMapper.insert(dimension);
                dimensionCodeMap.put(dimReq.getCode(), dimension.getId());
            }
            
            // 创建题目
            if (request.getQuestions() != null) {
                for (ScaleRequest.QuestionRequest qReq : request.getQuestions()) {
                    Question question = new Question();
                    question.setScaleId(scaleId);
                    question.setQuestionNo(qReq.getQuestionNo());
                    question.setContent(qReq.getContent());
                    question.setQuestionType(Question.QuestionType.valueOf(qReq.getQuestionType()));
                    question.setOptions(qReq.getOptions());
                    question.setScoringRule(qReq.getScoringRule());
                    question.setIsReverse(qReq.getIsReverse());
                    question.setIsRequired(qReq.getIsRequired());
                    if (StringUtils.hasText(qReq.getDimensionCode())) {
                        question.setDimensionId(dimensionCodeMap.get(qReq.getDimensionCode()));
                    }
                    questionMapper.insert(question);
                }
            }
        }
        
        return scaleId;
    }
    
    @Override
    @Transactional
    public void updateScale(ScaleRequest request) {
        Scale scale = scaleMapper.selectById(request.getId());
        if (scale == null) {
            throw new RuntimeException("量表不存在");
        }
        
        scale.setName(request.getName());
        scale.setCategory(request.getCategory());
        scale.setDescription(request.getDescription());
        scale.setInstructions(request.getInstruction());
        scale.setApplicablePopulation(request.getApplicablePopulation());
        scale.setEstimatedMinutes(request.getEstimatedTime());
        scale.setScoringMethod(request.getScoringMethod());
        scale.setInterpretationGuide(request.getInterpretationGuide());
        scale.setRiskThreshold(request.getRiskThresholds());
        scale.setIsActive(request.getIsActive());
        scale.setIsPublic(request.getIsPublic());
        
        scaleMapper.updateById(scale);
    }
    
    @Override
    @Transactional
    public void deleteScale(Long scaleId) {
        Scale scale = scaleMapper.selectById(scaleId);
        if (scale == null) {
            throw new RuntimeException("量表不存在");
        }
        
        // 删除题目
        questionMapper.delete(new LambdaQueryWrapper<Question>().eq(Question::getScaleId, scaleId));
        // 删除维度
        dimensionMapper.delete(new LambdaQueryWrapper<ScaleDimension>().eq(ScaleDimension::getScaleId, scaleId));
        // 删除量表
        scaleMapper.deleteById(scaleId);
    }
    
    @Override
    public void setScalePublic(Long scaleId, Boolean isPublic) {
        Scale scale = scaleMapper.selectById(scaleId);
        if (scale == null) {
            throw new RuntimeException("量表不存在");
        }
        scale.setIsPublic(isPublic);
        scaleMapper.updateById(scale);
    }
    
    @Override
    public void setScaleActive(Long scaleId, Boolean isActive) {
        Scale scale = scaleMapper.selectById(scaleId);
        if (scale == null) {
            throw new RuntimeException("量表不存在");
        }
        scale.setIsActive(isActive);
        scaleMapper.updateById(scale);
    }
    
    @Override
    public Long countScales(Boolean isActive) {
        LambdaQueryWrapper<Scale> wrapper = new LambdaQueryWrapper<>();
        if (isActive != null) {
            wrapper.eq(Scale::getIsActive, isActive);
        }
        return scaleMapper.selectCount(wrapper);
    }
    
    @Override
    public List<Map<String, Object>> getScaleOptions() {
        LambdaQueryWrapper<Scale> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Scale::getIsActive, true)
               .orderByAsc(Scale::getName);
        List<Scale> scales = scaleMapper.selectList(wrapper);
        return scales.stream().map(s -> {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", s.getId());
            map.put("name", s.getName());
            return map;
        }).collect(Collectors.toList());
    }
    
    private ScaleVO convertToSimpleVO(Scale scale) {
        ScaleVO vo = new ScaleVO();
        vo.setId(scale.getId());
        vo.setName(scale.getName());
        vo.setCode(scale.getCode());
        vo.setCategory(scale.getCategory());
        vo.setDescription(scale.getDescription());
        vo.setApplicablePopulation(scale.getApplicablePopulation());
        vo.setEstimatedTime(scale.getEstimatedMinutes());
        vo.setTotalQuestions(scale.getTotalQuestions());
        vo.setIsActive(scale.getIsActive());
        vo.setIsPublic(scale.getIsPublic());
        vo.setIsRecommended(scale.getIsRecommended());
        vo.setCreatedTime(scale.getCreatedTime());
        
        if (scale.getCreatedBy() != null) {
            User creator = userMapper.selectById(scale.getCreatedBy());
            if (creator != null) {
                vo.setCreatorName(creator.getRealName());
            }
        }
        
        return vo;
    }
    
    private ScaleVO convertToDetailVO(Scale scale) {
        ScaleVO vo = convertToSimpleVO(scale);
        vo.setInstruction(scale.getInstructions());
        vo.setScoringMethod(scale.getScoringMethod());
        vo.setInterpretationGuide(scale.getInterpretationGuide());
        vo.setRiskThresholds(scale.getRiskThreshold());
        vo.setUpdatedTime(scale.getUpdatedTime());
        
        // 获取维度
        List<ScaleDimension> dimensions = dimensionMapper.selectList(
                new LambdaQueryWrapper<ScaleDimension>()
                        .eq(ScaleDimension::getScaleId, scale.getId())
                        .orderByAsc(ScaleDimension::getOrderNum));
        vo.setDimensions(dimensions.stream().map(d -> {
            ScaleVO.DimensionVO dvo = new ScaleVO.DimensionVO();
            dvo.setId(d.getId());
            dvo.setName(d.getName());
            dvo.setCode(d.getCode());
            dvo.setDescription(d.getDescription());
            dvo.setWeight(d.getWeight() != null ? d.getWeight().doubleValue() : 1.0);
            dvo.setSortOrder(d.getOrderNum());
            return dvo;
        }).collect(Collectors.toList()));
        
        // 获取题目
        List<Question> questions = questionMapper.selectList(
                new LambdaQueryWrapper<Question>()
                        .eq(Question::getScaleId, scale.getId())
                        .orderByAsc(Question::getQuestionNo));
        vo.setQuestions(questions.stream().map(q -> {
            ScaleVO.QuestionVO qvo = new ScaleVO.QuestionVO();
            qvo.setId(q.getId());
            qvo.setQuestionNo(q.getQuestionNo());
            qvo.setContent(q.getContent());
            qvo.setQuestionType(q.getQuestionType().name());
            qvo.setDimensionId(q.getDimensionId());
            qvo.setOptions(q.getOptions());
            qvo.setScoringRule(q.getScoringRule());
            qvo.setIsReverse(q.getIsReverse());
            qvo.setIsRequired(q.getIsRequired());
            return qvo;
        }).collect(Collectors.toList()));
        
        return vo;
    }
}
