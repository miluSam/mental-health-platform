package org.hst.mentalhealth.controller;

import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.common.Result;
import org.hst.mentalhealth.dto.GroupTaskRequest;
import org.hst.mentalhealth.dto.GroupTaskVO;
import org.hst.mentalhealth.service.GroupTaskService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 团体测评任务控制器
 */
@RestController
@RequestMapping("/teacher/group-tasks")
@RequiredArgsConstructor
public class GroupTaskController {
    
    private final GroupTaskService groupTaskService;
    
    @GetMapping
    public Result<List<GroupTaskVO>> getMyTasks(Authentication authentication) {
        try {
            Long teacherId = Long.parseLong(authentication.getName());
            List<GroupTaskVO> tasks = groupTaskService.getTeacherTasks(teacherId);
            return Result.success(tasks);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @GetMapping("/{id}")
    public Result<GroupTaskVO> getTaskById(@PathVariable Long id) {
        try {
            GroupTaskVO task = groupTaskService.getTaskById(id);
            return Result.success(task);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @PostMapping
    public Result<GroupTaskVO> createTask(Authentication authentication, @RequestBody GroupTaskRequest request) {
        try {
            Long teacherId = Long.parseLong(authentication.getName());
            GroupTaskVO task = groupTaskService.createTask(teacherId, request);
            return Result.success(task);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
    
    @PostMapping("/{id}/cancel")
    public Result<?> cancelTask(Authentication authentication, @PathVariable Long id) {
        try {
            Long teacherId = Long.parseLong(authentication.getName());
            groupTaskService.cancelTask(teacherId, id);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(500, e.getMessage(), null);
        }
    }
}
