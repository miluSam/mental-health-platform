package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.common.PageResult;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.QuestionRequest;
import org.hst.mentalhealth.dto.ScaleRequest;
import org.hst.mentalhealth.dto.ScaleVO;
import org.hst.mentalhealth.entity.Question;
import org.hst.mentalhealth.entity.Scale;
import org.hst.mentalhealth.service.QuestionService;
import org.hst.mentalhealth.service.ScaleService;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 量表管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin/scales")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class ScaleController {
    
    private final ScaleService scaleService;
    private final QuestionService questionService;
    
    /**
     * 分页查询量表列表
     */
    @GetMapping
    public Result<PageResult<ScaleVO>> getScaleList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Scale.ScaleCategory category,
            @RequestParam(required = false) Boolean isPublic,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) String keyword) {
        try {
            PageResult<ScaleVO> result = scaleService.getScaleList(page, size, category, isPublic, isActive, keyword);
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询量表列表失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 获取量表详情
     */
    @GetMapping("/{scaleId}")
    public Result<ScaleVO> getScaleDetail(@PathVariable Long scaleId) {
        try {
            ScaleVO scale = scaleService.getScaleDetail(scaleId);
            return Result.success(scale);
        } catch (Exception e) {
            log.error("获取量表详情失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 创建量表
     */
    @PostMapping
    public Result<Long> createScale(@Valid @RequestBody ScaleRequest request) {
        try {
            // TODO: 从token中获取当前用户ID
            Long createdBy = 1L;
            Long scaleId = scaleService.createScale(request, createdBy);
            return Result.success("量表创建成功", scaleId);
        } catch (Exception e) {
            log.error("创建量表失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 更新量表
     */
    @PutMapping("/{scaleId}")
    public Result<String> updateScale(
            @PathVariable Long scaleId,
            @Valid @RequestBody ScaleRequest request) {
        try {
            request.setId(scaleId);
            scaleService.updateScale(request);
            return Result.success("量表更新成功");
        } catch (Exception e) {
            log.error("更新量表失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 删除量表
     */
    @DeleteMapping("/{scaleId}")
    public Result<String> deleteScale(@PathVariable Long scaleId) {
        try {
            scaleService.deleteScale(scaleId);
            return Result.success("量表删除成功");
        } catch (Exception e) {
            log.error("删除量表失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 设置量表是否对学生开放
     */
    @PutMapping("/{scaleId}/public")
    public Result<String> setScalePublic(
            @PathVariable Long scaleId,
            @RequestParam Boolean isPublic) {
        try {
            scaleService.setScalePublic(scaleId, isPublic);
            return Result.success(isPublic ? "量表已对学生开放" : "量表已对学生关闭");
        } catch (Exception e) {
            log.error("设置量表开放状态失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 设置量表启用状态
     */
    @PutMapping("/{scaleId}/active")
    public Result<String> setScaleActive(
            @PathVariable Long scaleId,
            @RequestParam Boolean isActive) {
        try {
            scaleService.setScaleActive(scaleId, isActive);
            return Result.success(isActive ? "量表已启用" : "量表已禁用");
        } catch (Exception e) {
            log.error("设置量表启用状态失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 统计量表数量
     */
    @GetMapping("/count")
    public Result<Long> countScales(@RequestParam(required = false) Boolean isActive) {
        try {
            Long count = scaleService.countScales(isActive);
            return Result.success(count);
        } catch (Exception e) {
            log.error("统计量表数量失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    // ==================== 题目管理 ====================
    
    /**
     * 获取量表的所有题目
     */
    @GetMapping("/{scaleId}/questions")
    public Result<List<Question>> getQuestions(@PathVariable Long scaleId) {
        try {
            List<Question> questions = questionService.getQuestionsByScaleId(scaleId);
            return Result.success(questions);
        } catch (Exception e) {
            log.error("获取题目列表失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 添加题目
     */
    @PostMapping("/{scaleId}/questions")
    public Result<Long> addQuestion(@PathVariable Long scaleId, @RequestBody QuestionRequest request) {
        try {
            request.setScaleId(scaleId);
            Long questionId = questionService.createQuestion(request);
            return Result.success("题目添加成功", questionId);
        } catch (Exception e) {
            log.error("添加题目失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 更新题目
     */
    @PutMapping("/questions/{questionId}")
    public Result<String> updateQuestion(@PathVariable Long questionId, @RequestBody QuestionRequest request) {
        try {
            request.setId(questionId);
            questionService.updateQuestion(request);
            return Result.success("题目更新成功");
        } catch (Exception e) {
            log.error("更新题目失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    /**
     * 删除题目
     */
    @DeleteMapping("/questions/{questionId}")
    public Result<String> deleteQuestion(@PathVariable Long questionId) {
        try {
            questionService.deleteQuestion(questionId);
            return Result.success("题目删除成功");
        } catch (Exception e) {
            log.error("删除题目失败: {}", e.getMessage());
            return Result.error(500, e.getMessage(), null);
        }
    }
}
