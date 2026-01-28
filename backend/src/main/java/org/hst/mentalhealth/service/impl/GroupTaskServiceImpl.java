package org.hst.mentalhealth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.dto.GroupTaskRequest;
import org.hst.mentalhealth.dto.GroupTaskVO;
import org.hst.mentalhealth.entity.*;
import org.hst.mentalhealth.mapper.*;
import org.hst.mentalhealth.service.GroupTaskService;
import org.hst.mentalhealth.service.MessageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GroupTaskServiceImpl implements GroupTaskService {
    
    private final GroupAssessmentTaskMapper taskMapper;
    private final GroupAssessmentParticipantMapper participantMapper;
    private final ScaleMapper scaleMapper;
    private final StudentMapper studentMapper;
    private final UserMapper userMapper;
    private final AssessmentMapper assessmentMapper;
    private final MessageMapper messageMapper;
    private final MessageService messageService;
    
    @Override
    public List<GroupTaskVO> getTeacherTasks(Long teacherId) {
        LambdaQueryWrapper<GroupAssessmentTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GroupAssessmentTask::getCreatedBy, teacherId)
               .orderByDesc(GroupAssessmentTask::getCreatedTime);
        return taskMapper.selectList(wrapper).stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public GroupTaskVO getTaskById(Long id) {
        GroupAssessmentTask task = taskMapper.selectById(id);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        return toVO(task);
    }
    
    @Override
    @Transactional
    public GroupTaskVO createTask(Long teacherId, GroupTaskRequest request) {
        // 验证量表存在
        Scale scale = scaleMapper.selectById(request.getScaleId());
        if (scale == null) {
            throw new RuntimeException("量表不存在");
        }
        
        GroupAssessmentTask.TargetType targetType = parseTargetType(request.getTargetType());
        
        // 计算目标学生数
        int targetCount = countTargetStudents(targetType, request.getTargetValue());
        
        GroupAssessmentTask task = new GroupAssessmentTask();
        task.setTaskName(request.getTaskName());
        task.setScaleId(request.getScaleId());
        task.setTargetType(targetType);
        task.setTargetValue(request.getTargetValue());
        task.setDescription(request.getDescription());
        task.setStartTime(request.getStartTime() != null ? request.getStartTime() : LocalDateTime.now());
        task.setEndTime(request.getDeadline() != null ? request.getDeadline() : request.getEndTime());
        task.setStatus(GroupAssessmentTask.TaskStatus.PUBLISHED);
        task.setTotalTarget(targetCount);
        task.setCompletedCount(0);
        task.setCreatedBy(teacherId);
        task.setCreatedTime(LocalDateTime.now());
        task.setUpdatedTime(LocalDateTime.now());
        
        taskMapper.insert(task);
        
        // 向目标学生发送通知
        sendTaskNotifications(task, scale.getName());
        
        return toVO(task);
    }
    
    @Override
    public void cancelTask(Long teacherId, Long taskId) {
        GroupAssessmentTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        if (!task.getCreatedBy().equals(teacherId)) {
            throw new RuntimeException("无权操作此任务");
        }
        task.setStatus(GroupAssessmentTask.TaskStatus.CANCELLED);
        task.setUpdatedTime(LocalDateTime.now());
        taskMapper.updateById(task);
        
        // 更新相关消息，添加取消标记
        updateMessagesForCancelledTask(taskId);
    }
    
    private void updateMessagesForCancelledTask(Long taskId) {
        try {
            // 更新包含该任务ID的消息，添加取消标记
            String taskIdTag = "[TASKID:" + taskId + "]";
            
            // 查找包含该任务ID标记的消息
            LambdaQueryWrapper<Message> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Message::getMessageType, Message.MessageType.ASSESSMENT_REMINDER)
                       .like(Message::getContent, taskIdTag);
            List<Message> messages = messageMapper.selectList(queryWrapper);
            
            for (Message message : messages) {
                // 在内容中添加取消标记
                String content = message.getContent();
                if (!content.contains("[CANCELLED]")) {
                    content = content + " [CANCELLED]";
                    message.setContent(content);
                    messageMapper.updateById(message);
                }
            }
            
            log.info("已更新 {} 条消息的取消状态，任务ID: {}", messages.size(), taskId);
        } catch (Exception e) {
            log.warn("更新取消任务消息失败", e);
        }
    }
    
    @Override
    public void updateTaskStatus() {
        // 更新已过期的任务状态
        LambdaQueryWrapper<GroupAssessmentTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GroupAssessmentTask::getStatus, GroupAssessmentTask.TaskStatus.PUBLISHED)
               .lt(GroupAssessmentTask::getEndTime, LocalDateTime.now());
        
        List<GroupAssessmentTask> expiredTasks = taskMapper.selectList(wrapper);
        for (GroupAssessmentTask task : expiredTasks) {
            task.setStatus(GroupAssessmentTask.TaskStatus.COMPLETED);
            task.setUpdatedTime(LocalDateTime.now());
            taskMapper.updateById(task);
        }
    }
    
    @Override
    public List<GroupTaskVO> getStudentPendingTasks(Long studentId) {
        // 获取学生信息
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            return List.of();
        }
        
        // 查询适用于该学生的活跃任务
        LambdaQueryWrapper<GroupAssessmentTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GroupAssessmentTask::getStatus, GroupAssessmentTask.TaskStatus.PUBLISHED)
               .gt(GroupAssessmentTask::getEndTime, LocalDateTime.now());
        
        List<GroupAssessmentTask> tasks = taskMapper.selectList(wrapper);
        
        return tasks.stream()
                .filter(task -> isTaskApplicableToStudent(task, student))
                .filter(task -> !hasCompletedTask(studentId, task))
                .map(this::toVO)
                .collect(Collectors.toList());
    }
    
    private boolean isTaskApplicableToStudent(GroupAssessmentTask task, Student student) {
        if (task.getTargetType() == null) return false;
        return switch (task.getTargetType()) {
            case ALL -> true;
            case COLLEGE -> task.getTargetValue().equals(student.getCollege());
            case MAJOR -> task.getTargetValue().equals(student.getMajor());
            case GRADE -> task.getTargetValue().equals(student.getGrade());
            case CLASS -> task.getTargetValue().equals(student.getClassName());
        };
    }
    
    private boolean hasCompletedTask(Long studentId, GroupAssessmentTask task) {
        LambdaQueryWrapper<Assessment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Assessment::getUserId, studentId)
               .eq(Assessment::getScaleId, task.getScaleId())
               .eq(Assessment::getStatus, Assessment.AssessmentStatus.COMPLETED)
               .ge(Assessment::getCreatedTime, task.getStartTime());
        return assessmentMapper.selectCount(wrapper) > 0;
    }
    
    private int countTargetStudents(GroupAssessmentTask.TargetType targetType, String targetValue) {
        if (targetType == GroupAssessmentTask.TargetType.ALL) {
            return Math.toIntExact(studentMapper.selectCount(null));
        }
        
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        switch (targetType) {
            case COLLEGE -> wrapper.eq(Student::getCollege, targetValue);
            case MAJOR -> wrapper.eq(Student::getMajor, targetValue);
            case GRADE -> wrapper.eq(Student::getGrade, targetValue);
            case CLASS -> wrapper.eq(Student::getClassName, targetValue);
        }
        return Math.toIntExact(studentMapper.selectCount(wrapper));
    }
    
    private void sendTaskNotifications(GroupAssessmentTask task, String scaleName) {
        // 获取目标学生
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        if (task.getTargetType() != GroupAssessmentTask.TargetType.ALL) {
            switch (task.getTargetType()) {
                case COLLEGE -> wrapper.eq(Student::getCollege, task.getTargetValue());
                case MAJOR -> wrapper.eq(Student::getMajor, task.getTargetValue());
                case GRADE -> wrapper.eq(Student::getGrade, task.getTargetValue());
                case CLASS -> wrapper.eq(Student::getClassName, task.getTargetValue());
            }
        }
        
        List<Student> students = studentMapper.selectList(wrapper);
        String taskInfo = task.getTaskName() + "（" + scaleName + "）";
        
        for (Student student : students) {
            try {
                // 创建参与者记录
                GroupAssessmentParticipant participant = new GroupAssessmentParticipant();
                participant.setTaskId(task.getId());
                participant.setUserId(student.getUserId());
                participant.setParticipationStatus(GroupAssessmentParticipant.ParticipationStatus.INVITED);
                participant.setInvitedTime(LocalDateTime.now());
                participantMapper.insert(participant);
                
                log.info("创建参与者记录，任务ID: {}, 用户ID: {}", task.getId(), student.getUserId());
                
                // 使用 sendAssessmentReminder 传入 scaleId，用于前端跳转
                messageService.sendAssessmentReminder(student.getUserId(), taskInfo, task.getScaleId(), task.getEndTime(), task.getId());
            } catch (Exception e) {
                log.warn("创建参与者记录或发送通知失败，学生ID: {}", student.getId(), e);
            }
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
    
    private GroupTaskVO toVO(GroupAssessmentTask task) {
        GroupTaskVO vo = new GroupTaskVO();
        vo.setId(task.getId());
        vo.setTaskName(task.getTaskName());
        vo.setScaleId(task.getScaleId());
        vo.setTargetType(task.getTargetType() != null ? task.getTargetType().name() : null);
        vo.setTargetValue(task.getTargetValue());
        vo.setStartTime(task.getStartTime());
        vo.setDeadline(task.getEndTime());
        vo.setEndTime(task.getEndTime());
        vo.setDescription(task.getDescription());
        vo.setStatus(task.getStatus() != null ? task.getStatus().name() : null);
        vo.setTargetCount(task.getTotalTarget());
        vo.setTotalTarget(task.getTotalTarget());
        vo.setCompletedCount(task.getCompletedCount());
        vo.setCreatedTime(task.getCreatedTime());
        
        // 目标类型文本
        if (task.getTargetType() != null) {
            vo.setTargetTypeText(switch (task.getTargetType()) {
                case ALL -> "全部学生";
                case COLLEGE -> "学院";
                case MAJOR -> "专业";
                case GRADE -> "年级";
                case CLASS -> "班级";
            });
        }
        
        // 状态文本
        if (task.getStatus() != null) {
            vo.setStatusText(switch (task.getStatus()) {
                case DRAFT -> "草稿";
                case PUBLISHED -> "已发布";
                case COMPLETED -> "已完成";
                case CANCELLED -> "已取消";
            });
        }
        
        // 完成率
        if (task.getTotalTarget() != null && task.getTotalTarget() > 0) {
            vo.setCompletionRate((double) task.getCompletedCount() / task.getTotalTarget() * 100);
        } else {
            vo.setCompletionRate(0.0);
        }
        
        // 量表名称
        Scale scale = scaleMapper.selectById(task.getScaleId());
        if (scale != null) {
            vo.setScaleName(scale.getName());
        }
        
        // 创建人
        User user = userMapper.selectById(task.getCreatedBy());
        if (user != null) {
            vo.setCreatedByName(user.getRealName());
        }
        
        return vo;
    }
}
