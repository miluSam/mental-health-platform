package org.hst.mentalhealth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.dto.QuestionRequest;
import org.hst.mentalhealth.entity.Question;
import org.hst.mentalhealth.entity.Scale;
import org.hst.mentalhealth.mapper.QuestionMapper;
import org.hst.mentalhealth.mapper.ScaleMapper;
import org.hst.mentalhealth.service.QuestionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionServiceImpl implements QuestionService {
    
    private final QuestionMapper questionMapper;
    private final ScaleMapper scaleMapper;
    
    @Override
    public List<Question> getQuestionsByScaleId(Long scaleId) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Question::getScaleId, scaleId)
               .orderByAsc(Question::getQuestionNo);
        return questionMapper.selectList(wrapper);
    }
    
    @Override
    public Question getQuestionById(Long id) {
        return questionMapper.selectById(id);
    }
    
    @Override
    @Transactional
    public Long createQuestion(QuestionRequest request) {
        Question question = new Question();
        question.setScaleId(request.getScaleId());
        question.setDimensionId(request.getDimensionId());
        question.setQuestionNo(request.getQuestionNo());
        question.setOrderNum(request.getQuestionNo());
        question.setContent(request.getContent());
        question.setQuestionType(parseQuestionType(request.getQuestionType()));
        question.setOptions(request.getOptions());
        question.setScoringRule(request.getScoringRule() != null ? request.getScoringRule() : "{\"type\":\"direct\"}");
        question.setIsReverse(request.getIsReverse() != null ? request.getIsReverse() : false);
        question.setIsRequired(request.getIsRequired() != null ? request.getIsRequired() : true);
        question.setCreatedTime(LocalDateTime.now());
        
        questionMapper.insert(question);
        
        // 更新量表题目数
        updateScaleQuestionCount(request.getScaleId());
        
        log.info("创建题目成功: scaleId={}, questionNo={}", request.getScaleId(), request.getQuestionNo());
        return question.getId();
    }
    
    @Override
    @Transactional
    public void updateQuestion(QuestionRequest request) {
        Question question = questionMapper.selectById(request.getId());
        if (question == null) {
            throw new RuntimeException("题目不存在");
        }
        
        if (request.getQuestionNo() != null) {
            question.setQuestionNo(request.getQuestionNo());
            question.setOrderNum(request.getQuestionNo());
        }
        if (request.getContent() != null) {
            question.setContent(request.getContent());
        }
        if (request.getQuestionType() != null) {
            question.setQuestionType(parseQuestionType(request.getQuestionType()));
        }
        if (request.getOptions() != null) {
            question.setOptions(request.getOptions());
        }
        if (request.getScoringRule() != null) {
            question.setScoringRule(request.getScoringRule());
        }
        if (request.getIsReverse() != null) {
            question.setIsReverse(request.getIsReverse());
        }
        if (request.getIsRequired() != null) {
            question.setIsRequired(request.getIsRequired());
        }
        if (request.getDimensionId() != null) {
            question.setDimensionId(request.getDimensionId());
        }
        
        questionMapper.updateById(question);
        log.info("更新题目成功: id={}", request.getId());
    }
    
    @Override
    @Transactional
    public void deleteQuestion(Long id) {
        Question question = questionMapper.selectById(id);
        if (question == null) {
            throw new RuntimeException("题目不存在");
        }
        
        Long scaleId = question.getScaleId();
        questionMapper.deleteById(id);
        
        // 更新量表题目数
        updateScaleQuestionCount(scaleId);
        
        log.info("删除题目成功: id={}", id);
    }
    
    @Override
    @Transactional
    public void deleteQuestionsByScaleId(Long scaleId) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Question::getScaleId, scaleId);
        questionMapper.delete(wrapper);
        log.info("删除量表所有题目: scaleId={}", scaleId);
    }
    
    private void updateScaleQuestionCount(Long scaleId) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Question::getScaleId, scaleId);
        Long count = questionMapper.selectCount(wrapper);
        
        Scale scale = scaleMapper.selectById(scaleId);
        if (scale != null) {
            scale.setTotalQuestions(count.intValue());
            scaleMapper.updateById(scale);
        }
    }
    
    private Question.QuestionType parseQuestionType(String type) {
        if (type == null) return Question.QuestionType.SINGLE_CHOICE;
        try {
            return Question.QuestionType.valueOf(type.toUpperCase());
        } catch (Exception e) {
            return Question.QuestionType.SINGLE_CHOICE;
        }
    }
}
