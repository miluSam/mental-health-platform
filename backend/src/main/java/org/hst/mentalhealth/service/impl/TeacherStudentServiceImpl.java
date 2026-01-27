package org.hst.mentalhealth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.common.PageResult;
import org.hst.mentalhealth.dto.*;
import org.hst.mentalhealth.entity.*;
import org.hst.mentalhealth.mapper.*;
import org.hst.mentalhealth.service.TeacherStudentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TeacherStudentServiceImpl implements TeacherStudentService {
    
    private final StudentMapper studentMapper;
    private final UserMapper userMapper;
    private final AssessmentMapper assessmentMapper;
    private final ScaleMapper scaleMapper;
    private final FocusStudentMapper focusStudentMapper;
    private final FollowUpRecordMapper followUpRecordMapper;
    private final TeacherMapper teacherMapper;
    
    @Override
    public PageResult<TeacherStudentVO> getStudentList(Long teacherId, String keyword, String grade,
            String className, String riskLevel, Integer page, Integer size) {
        
        // 获取关注列表
        Map<Long, FocusStudent> focusMap = getFocusMap(teacherId);
        
        // 先查询所有符合基本条件的学生，再进行关键词和风险等级过滤
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(grade)) {
            wrapper.eq(Student::getGrade, grade);
        }
        if (StringUtils.hasText(className)) {
            wrapper.eq(Student::getClassName, className);
        }
        
        // 查询所有符合条件的学生（不分页）
        List<Student> allStudents = studentMapper.selectList(wrapper);
        
        // 过滤并转换
        List<TeacherStudentVO> filteredList = new ArrayList<>();
        for (Student student : allStudents) {
            User user = userMapper.selectById(student.getUserId());
            if (user == null) continue;
            
            // 关键词过滤
            if (StringUtils.hasText(keyword)) {
                boolean match = (student.getStudentNo() != null && student.getStudentNo().contains(keyword))
                        || (user.getRealName() != null && user.getRealName().contains(keyword))
                        || (user.getPhone() != null && user.getPhone().contains(keyword));
                if (!match) continue;
            }
            
            TeacherStudentVO vo = convertToStudentVO(student, user, focusMap);
            
            // 风险等级过滤
            if (StringUtils.hasText(riskLevel) && !riskLevel.equalsIgnoreCase(vo.getRiskLevel())) {
                continue;
            }
            
            filteredList.add(vo);
        }
        
        // 手动分页
        long total = filteredList.size();
        int fromIndex = (page - 1) * size;
        int toIndex = Math.min(fromIndex + size, (int) total);
        
        List<TeacherStudentVO> pagedList = fromIndex < total 
                ? filteredList.subList(fromIndex, toIndex) 
                : new ArrayList<>();
        
        long pages = (total + size - 1) / size;
        return new PageResult<>(total, pages, (long) page, (long) size, pagedList);
    }
    
    @Override
    public TeacherStudentVO getStudentDetail(Long teacherId, Long studentId) {
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            throw new RuntimeException("学生不存在");
        }
        
        User user = userMapper.selectById(student.getUserId());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        Map<Long, FocusStudent> focusMap = getFocusMap(teacherId);
        return convertToStudentVO(student, user, focusMap);
    }
    
    @Override
    public List<AssessmentHistoryVO> getStudentAssessments(Long teacherId, Long studentId) {
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            throw new RuntimeException("学生不存在");
        }
        
        LambdaQueryWrapper<Assessment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Assessment::getUserId, student.getUserId())
               .eq(Assessment::getStatus, Assessment.AssessmentStatus.COMPLETED)
               .orderByDesc(Assessment::getCompleteTime);
        
        List<Assessment> assessments = assessmentMapper.selectList(wrapper);
        
        return assessments.stream().map(a -> {
            AssessmentHistoryVO vo = new AssessmentHistoryVO();
            vo.setId(a.getId());
            vo.setScaleId(a.getScaleId());
            
            Scale scale = scaleMapper.selectById(a.getScaleId());
            if (scale != null) {
                vo.setScaleName(scale.getName());
            }
            
            vo.setCompleteTime(a.getCompleteTime());
            vo.setTotalScore(a.getTotalScore());
            vo.setRiskLevel(a.getRiskLevel());
            vo.setRiskLevelText(getRiskLevelText(a.getRiskLevel()));
            
            return vo;
        }).collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void addFocusStudent(Long teacherId, FocusStudentRequest request) {
        // 检查是否已关注
        LambdaQueryWrapper<FocusStudent> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(FocusStudent::getTeacherId, teacherId)
                   .eq(FocusStudent::getStudentId, request.getStudentId());
        if (focusStudentMapper.selectCount(existWrapper) > 0) {
            throw new RuntimeException("该学生已在重点关注列表中");
        }
        
        FocusStudent focus = new FocusStudent();
        focus.setTeacherId(teacherId);
        focus.setStudentId(request.getStudentId());
        focus.setFocusReason(request.getFocusReason());
        focus.setRiskLevel(parseRiskLevel(request.getRiskLevel()));
        focus.setInterventionStatus(FocusStudent.InterventionStatus.NONE);
        focus.setNotes(request.getNotes());
        focus.setCreatedTime(LocalDateTime.now());
        focus.setUpdatedTime(LocalDateTime.now());
        
        focusStudentMapper.insert(focus);
        log.info("教师 {} 添加重点关注学生 {}", teacherId, request.getStudentId());
    }
    
    @Override
    @Transactional
    public void removeFocusStudent(Long teacherId, Long focusId) {
        FocusStudent focus = focusStudentMapper.selectById(focusId);
        if (focus == null || !focus.getTeacherId().equals(teacherId)) {
            throw new RuntimeException("关注记录不存在或无权操作");
        }
        
        focusStudentMapper.deleteById(focusId);
        log.info("教师 {} 取消重点关注 {}", teacherId, focusId);
    }
    
    @Override
    public List<FocusStudentVO> getFocusStudents(Long teacherId, String status) {
        LambdaQueryWrapper<FocusStudent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FocusStudent::getTeacherId, teacherId)
               .orderByDesc(FocusStudent::getCreatedTime);
        
        if (StringUtils.hasText(status) && !"all".equalsIgnoreCase(status)) {
            wrapper.eq(FocusStudent::getInterventionStatus, parseInterventionStatus(status));
        }
        
        List<FocusStudent> focusList = focusStudentMapper.selectList(wrapper);
        
        return focusList.stream().map(this::convertToFocusStudentVO).collect(Collectors.toList());
    }
    
    @Override
    public FocusStudentVO getFocusStudentDetail(Long teacherId, Long focusId) {
        FocusStudent focus = focusStudentMapper.selectById(focusId);
        if (focus == null || !focus.getTeacherId().equals(teacherId)) {
            throw new RuntimeException("关注记录不存在或无权访问");
        }
        
        return convertToFocusStudentVO(focus);
    }
    
    @Override
    @Transactional
    public void addFollowUpRecord(Long teacherId, FollowUpRequest request) {
        FocusStudent focus = focusStudentMapper.selectById(request.getFocusStudentId());
        if (focus == null || !focus.getTeacherId().equals(teacherId)) {
            throw new RuntimeException("关注记录不存在或无权操作");
        }
        
        FollowUpRecord record = new FollowUpRecord();
        record.setFocusStudentId(request.getFocusStudentId());
        record.setTeacherId(teacherId);
        record.setContent(request.getContent());
        record.setRecordTime(LocalDateTime.now());
        
        followUpRecordMapper.insert(record);
        
        // 更新干预状态
        if (StringUtils.hasText(request.getInterventionStatus())) {
            focus.setInterventionStatus(parseInterventionStatus(request.getInterventionStatus()));
            focus.setUpdatedTime(LocalDateTime.now());
            focusStudentMapper.updateById(focus);
        }
        
        log.info("教师 {} 添加跟进记录，关注ID: {}", teacherId, request.getFocusStudentId());
    }
    
    @Override
    @Transactional
    public void updateInterventionStatus(Long teacherId, Long focusId, String status) {
        FocusStudent focus = focusStudentMapper.selectById(focusId);
        if (focus == null || !focus.getTeacherId().equals(teacherId)) {
            throw new RuntimeException("关注记录不存在或无权操作");
        }
        
        focus.setInterventionStatus(parseInterventionStatus(status));
        focus.setUpdatedTime(LocalDateTime.now());
        focusStudentMapper.updateById(focus);
    }
    
    // ==================== 私有方法 ====================
    
    private Map<Long, FocusStudent> getFocusMap(Long teacherId) {
        LambdaQueryWrapper<FocusStudent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FocusStudent::getTeacherId, teacherId);
        List<FocusStudent> focusList = focusStudentMapper.selectList(wrapper);
        return focusList.stream().collect(Collectors.toMap(FocusStudent::getStudentId, f -> f, (a, b) -> a));
    }
    
    private TeacherStudentVO convertToStudentVO(Student student, User user, Map<Long, FocusStudent> focusMap) {
        TeacherStudentVO vo = new TeacherStudentVO();
        vo.setId(student.getId());
        vo.setUserId(student.getUserId());
        vo.setStudentNo(student.getStudentNo());
        vo.setName(user.getRealName());
        vo.setGender(student.getGender());
        vo.setGrade(student.getGrade());
        vo.setMajor(student.getMajor());
        vo.setCollege(student.getCollege());
        vo.setClassName(student.getClassName());
        vo.setPhone(maskPhone(user.getPhone()));
        vo.setEmail(user.getEmail());
        
        // 获取最近测评
        LambdaQueryWrapper<Assessment> assessWrapper = new LambdaQueryWrapper<>();
        assessWrapper.eq(Assessment::getUserId, student.getUserId())
                    .eq(Assessment::getStatus, Assessment.AssessmentStatus.COMPLETED)
                    .orderByDesc(Assessment::getCompleteTime)
                    .last("LIMIT 1");
        Assessment latestAssessment = assessmentMapper.selectOne(assessWrapper);
        
        if (latestAssessment != null) {
            Scale scale = scaleMapper.selectById(latestAssessment.getScaleId());
            if (scale != null) {
                vo.setLatestScaleName(scale.getName());
            }
            vo.setLatestAssessmentTime(latestAssessment.getCompleteTime());
            vo.setLatestScore(latestAssessment.getTotalScore());
            vo.setRiskLevel(latestAssessment.getRiskLevel() != null ? latestAssessment.getRiskLevel().name() : null);
            vo.setRiskLevelText(getRiskLevelText(latestAssessment.getRiskLevel()));
        }
        
        // 关注状态
        FocusStudent focus = focusMap.get(student.getId());
        if (focus != null) {
            vo.setIsFocused(true);
            vo.setFocusId(focus.getId());
            vo.setFocusReason(focus.getFocusReason());
            vo.setFocusDate(focus.getCreatedTime());
        } else {
            vo.setIsFocused(false);
        }
        
        // 统计信息
        LambdaQueryWrapper<Assessment> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.eq(Assessment::getUserId, student.getUserId())
                   .eq(Assessment::getStatus, Assessment.AssessmentStatus.COMPLETED);
        vo.setTotalAssessments(Math.toIntExact(assessmentMapper.selectCount(countWrapper)));
        
        countWrapper.eq(Assessment::getRiskLevel, Assessment.RiskLevel.HIGH);
        vo.setHighRiskCount(Math.toIntExact(assessmentMapper.selectCount(countWrapper)));
        
        return vo;
    }
    
    private FocusStudentVO convertToFocusStudentVO(FocusStudent focus) {
        FocusStudentVO vo = new FocusStudentVO();
        vo.setFocusId(focus.getId());
        vo.setFocusReason(focus.getFocusReason());
        vo.setFocusDate(focus.getCreatedTime());
        vo.setRiskLevel(focus.getRiskLevel() != null ? focus.getRiskLevel().name() : null);
        vo.setRiskLevelText(getRiskLevelText(focus.getRiskLevel()));
        vo.setInterventionStatus(focus.getInterventionStatus() != null ? focus.getInterventionStatus().name() : null);
        vo.setInterventionStatusText(getInterventionStatusText(focus.getInterventionStatus()));
        vo.setNotes(focus.getNotes());
        
        // 获取学生信息
        Student student = studentMapper.selectById(focus.getStudentId());
        if (student != null) {
            vo.setId(student.getId());
            vo.setUserId(student.getUserId());
            vo.setStudentNo(student.getStudentNo());
            vo.setGender(student.getGender());
            vo.setGrade(student.getGrade());
            vo.setMajor(student.getMajor());
            vo.setClassName(student.getClassName());
            
            User user = userMapper.selectById(student.getUserId());
            if (user != null) {
                vo.setName(user.getRealName());
                vo.setPhone(maskPhone(user.getPhone()));
            }
            
            // 获取最近测评
            LambdaQueryWrapper<Assessment> assessWrapper = new LambdaQueryWrapper<>();
            assessWrapper.eq(Assessment::getUserId, student.getUserId())
                        .eq(Assessment::getStatus, Assessment.AssessmentStatus.COMPLETED)
                        .orderByDesc(Assessment::getCompleteTime)
                        .last("LIMIT 1");
            Assessment latestAssessment = assessmentMapper.selectOne(assessWrapper);
            
            if (latestAssessment != null) {
                Scale scale = scaleMapper.selectById(latestAssessment.getScaleId());
                if (scale != null) {
                    vo.setLatestScaleName(scale.getName());
                }
                vo.setLatestAssessmentTime(latestAssessment.getCompleteTime());
                vo.setLatestScore(latestAssessment.getTotalScore());
            }
        }
        
        // 获取跟进记录
        LambdaQueryWrapper<FollowUpRecord> recordWrapper = new LambdaQueryWrapper<>();
        recordWrapper.eq(FollowUpRecord::getFocusStudentId, focus.getId())
                    .orderByDesc(FollowUpRecord::getRecordTime);
        List<FollowUpRecord> records = followUpRecordMapper.selectList(recordWrapper);
        
        vo.setFollowUpCount(records.size());
        if (!records.isEmpty()) {
            vo.setLastFollowUpTime(records.get(0).getRecordTime());
        }
        
        List<FocusStudentVO.FollowUpRecord> recordVOs = records.stream().map(r -> {
            FocusStudentVO.FollowUpRecord rvo = new FocusStudentVO.FollowUpRecord();
            rvo.setId(r.getId());
            rvo.setContent(r.getContent());
            rvo.setRecordTime(r.getRecordTime());
            
            Teacher teacher = teacherMapper.selectOne(
                    new LambdaQueryWrapper<Teacher>().eq(Teacher::getUserId, r.getTeacherId()));
            if (teacher != null) {
                User teacherUser = userMapper.selectById(teacher.getUserId());
                if (teacherUser != null) {
                    rvo.setRecordBy(teacherUser.getRealName());
                }
            }
            return rvo;
        }).collect(Collectors.toList());
        vo.setFollowUpRecords(recordVOs);
        
        return vo;
    }
    
    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) return phone;
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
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
    
    private String getRiskLevelText(FocusStudent.RiskLevel level) {
        if (level == null) return "未知";
        switch (level) {
            case LOW: return "低风险";
            case MEDIUM: return "中风险";
            case HIGH: return "高风险";
            default: return "未知";
        }
    }
    
    private String getInterventionStatusText(FocusStudent.InterventionStatus status) {
        if (status == null) return "未知";
        switch (status) {
            case NONE: return "待干预";
            case PLANNED: return "已计划";
            case IN_PROGRESS: return "进行中";
            case COMPLETED: return "已完成";
            default: return "未知";
        }
    }
    
    private FocusStudent.RiskLevel parseRiskLevel(String level) {
        if (level == null) return FocusStudent.RiskLevel.MEDIUM;
        try {
            return FocusStudent.RiskLevel.valueOf(level.toUpperCase());
        } catch (Exception e) {
            return FocusStudent.RiskLevel.MEDIUM;
        }
    }
    
    private FocusStudent.InterventionStatus parseInterventionStatus(String status) {
        if (status == null) return FocusStudent.InterventionStatus.NONE;
        try {
            return FocusStudent.InterventionStatus.valueOf(status.toUpperCase());
        } catch (Exception e) {
            return FocusStudent.InterventionStatus.NONE;
        }
    }
}
