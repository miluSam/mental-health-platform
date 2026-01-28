package org.hst.mentalhealth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.dto.*;
import org.hst.mentalhealth.entity.*;
import org.hst.mentalhealth.mapper.*;
import org.hst.mentalhealth.service.AuthService;
import org.hst.mentalhealth.service.UserProfileService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户个人中心服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserProfileServiceImpl implements UserProfileService {
    
    private final UserMapper userMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final AssessmentMapper assessmentMapper;
    private final ScaleMapper scaleMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;
    
    @Override
    public UserProfileVO getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        UserProfileVO vo = new UserProfileVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setUserType(user.getUserType());
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setLastLoginTime(user.getLastLoginTime());
        vo.setCreatedTime(user.getCreatedTime());
        
        // 根据用户类型获取详细信息
        if (user.getUserType() == User.UserType.STUDENT) {
            Student student = studentMapper.selectOne(
                new LambdaQueryWrapper<Student>().eq(Student::getUserId, userId)
            );
            if (student != null) {
                UserProfileVO.StudentProfile studentProfile = new UserProfileVO.StudentProfile();
                studentProfile.setStudentNo(student.getStudentNo());
                studentProfile.setGender(student.getGender());
                studentProfile.setGrade(student.getGrade());
                studentProfile.setMajor(student.getMajor());
                studentProfile.setCollege(student.getCollege());
                studentProfile.setClassName(student.getClassName());
                studentProfile.setEmergencyContact(student.getEmergencyContact());
                studentProfile.setEmergencyPhone(student.getEmergencyPhone());
                studentProfile.setEmergencyRelation(student.getEmergencyRelation());
                vo.setStudentInfo(studentProfile);
                vo.setGender(student.getGender());
            }
        } else if (user.getUserType() == User.UserType.TEACHER) {
            Teacher teacher = teacherMapper.selectOne(
                new LambdaQueryWrapper<Teacher>().eq(Teacher::getUserId, userId)
            );
            if (teacher != null) {
                UserProfileVO.TeacherProfile teacherProfile = new UserProfileVO.TeacherProfile();
                teacherProfile.setTeacherNo(teacher.getTeacherNo());
                teacherProfile.setTitle(teacher.getTitle());
                teacherProfile.setDepartment(teacher.getDepartment());
                teacherProfile.setSpecialization(teacher.getSpecialization());
                teacherProfile.setConsultationAreas(teacher.getConsultationAreas());
                teacherProfile.setIsCounselor(teacher.getIsCounselor());
                vo.setTeacherInfo(teacherProfile);
            }
        }
        
        return vo;
    }
    
    @Override
    @Transactional
    public void updateProfile(Long userId, UserProfileRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 更新用户基本信息
        user.setRealName(request.getRealName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setUpdatedTime(LocalDateTime.now());
        userMapper.updateById(user);
        
        // 根据用户类型更新详细信息
        if (user.getUserType() == User.UserType.STUDENT) {
            Student student = studentMapper.selectOne(
                new LambdaQueryWrapper<Student>().eq(Student::getUserId, userId)
            );
            if (student != null) {
                student.setGender(request.getGender());
                student.setGrade(request.getGrade());
                student.setMajor(request.getMajor());
                student.setCollege(request.getCollege());
                student.setClassName(request.getClassName());
                student.setEmergencyContact(request.getEmergencyContact());
                student.setEmergencyPhone(request.getEmergencyPhone());
                student.setEmergencyRelation(request.getEmergencyRelation());
                student.setUpdatedTime(LocalDateTime.now());
                studentMapper.updateById(student);
            }
        } else if (user.getUserType() == User.UserType.TEACHER) {
            Teacher teacher = teacherMapper.selectOne(
                new LambdaQueryWrapper<Teacher>().eq(Teacher::getUserId, userId)
            );
            if (teacher != null) {
                teacher.setTitle(request.getTitle());
                teacher.setDepartment(request.getDepartment());
                teacher.setSpecialization(request.getSpecialization());
                teacher.setConsultationAreas(request.getConsultationAreas());
                teacher.setUpdatedTime(LocalDateTime.now());
                teacherMapper.updateById(teacher);
            }
        }
        
        log.info("用户 {} 更新个人信息成功", userId);
    }
    
    @Override
    public void changePassword(Long userId, ChangePasswordRequest request) {
        // 验证两次密码是否一致
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("两次输入的密码不一致");
        }
        
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 验证旧密码
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("当前密码错误");
        }
        
        // 更新密码
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setUpdatedTime(LocalDateTime.now());
        userMapper.updateById(user);
        
        // 使用户token失效，强制重新登录
        authService.invalidateUserToken(userId);
        
        log.info("用户 {} 修改密码成功，已踢出登录", userId);
    }
    
    @Override
    public List<AssessmentHistoryVO> getAssessmentHistory(Long userId) {
        List<AssessmentHistoryVO> result = new ArrayList<>();
        
        // 查询用户的测评记录
        LambdaQueryWrapper<Assessment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Assessment::getUserId, userId)
               .orderByDesc(Assessment::getCreatedTime);
        List<Assessment> assessments = assessmentMapper.selectList(wrapper);
        
        for (Assessment assessment : assessments) {
            AssessmentHistoryVO vo = new AssessmentHistoryVO();
            vo.setId(assessment.getId());
            vo.setScaleId(assessment.getScaleId());
            vo.setStartTime(assessment.getStartTime());
            vo.setCompleteTime(assessment.getCompleteTime());
            vo.setTotalScore(assessment.getTotalScore());
            vo.setRiskLevel(assessment.getRiskLevel());
            vo.setRiskLevelText(getRiskLevelText(assessment.getRiskLevel()));
            vo.setStatus(assessment.getStatus());
            vo.setStatusText(getStatusText(assessment.getStatus()));
            
            // 获取量表信息
            Scale scale = scaleMapper.selectById(assessment.getScaleId());
            if (scale != null) {
                vo.setScaleName(scale.getName());
                vo.setScaleDescription(scale.getDescription());
            }
            
            result.add(vo);
        }
        
        return result;
    }
    
    @Override
    public List<InterventionRecordVO> getInterventionRecords(Long userId) {
        // TODO: 实现干预记录查询，需要创建干预记录表
        // 目前返回空列表
        return new ArrayList<>();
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
}
