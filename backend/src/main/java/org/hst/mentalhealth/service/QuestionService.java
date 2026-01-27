package org.hst.mentalhealth.service;

import org.hst.mentalhealth.dto.QuestionRequest;
import org.hst.mentalhealth.entity.Question;

import java.util.List;

/**
 * 题目服务接口
 */
public interface QuestionService {
    
    /**
     * 获取量表的所有题目
     */
    List<Question> getQuestionsByScaleId(Long scaleId);
    
    /**
     * 获取题目详情
     */
    Question getQuestionById(Long id);
    
    /**
     * 创建题目
     */
    Long createQuestion(QuestionRequest request);
    
    /**
     * 更新题目
     */
    void updateQuestion(QuestionRequest request);
    
    /**
     * 删除题目
     */
    void deleteQuestion(Long id);
    
    /**
     * 批量删除题目
     */
    void deleteQuestionsByScaleId(Long scaleId);
}
