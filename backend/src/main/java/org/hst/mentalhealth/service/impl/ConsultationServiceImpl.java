package org.hst.mentalhealth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.dto.*;
import org.hst.mentalhealth.entity.*;
import org.hst.mentalhealth.mapper.*;
import org.hst.mentalhealth.service.ConsultationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConsultationServiceImpl implements ConsultationService {
    
    private final ConsultationMapper consultationMapper;
    private final TeacherMapper teacherMapper;
    private final StudentMapper studentMapper;
    private final UserMapper userMapper;
    private final AssessmentMapper assessmentMapper;
    private final ScaleMapper scaleMapper;
    
    @Override
    public List<CounselorVO> getAvailableCounselors() {
        // 获取所有心理咨询师（isCounselor = true）
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Teacher::getIsCounselor, true);
        List<Teacher> teachers = teacherMapper.selectList(wrapper);
        
        return teachers.stream().map(t -> {
            CounselorVO vo = new CounselorVO();
            vo.setId(t.getId());
            vo.setUserId(t.getUserId());
            vo.setTeacherNo(t.getTeacherNo());
            vo.setTitle(t.getTitle());
            vo.setDepartment(t.getDepartment());
            vo.setSpecialization(t.getSpecialization());
            vo.setConsultationAreas(t.getConsultationAreas());
            
            User user = userMapper.selectById(t.getUserId());
            if (user != null) {
                vo.setName(user.getRealName());
                vo.setPhone(maskPhone(user.getPhone()));
                vo.setEmail(user.getEmail());
            }
            return vo;
        }).collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public ConsultationVO createAppointment(Long studentUserId, ConsultationRequest request) {
        // 获取学生信息
        LambdaQueryWrapper<Student> studentWrapper = new LambdaQueryWrapper<>();
        studentWrapper.eq(Student::getUserId, studentUserId);
        Student student = studentMapper.selectOne(studentWrapper);
        if (student == null) {
            throw new RuntimeException("学生信息不存在");
        }
        
        // 验证教师
        Teacher teacher = teacherMapper.selectById(request.getTeacherId());
        if (teacher == null) {
            throw new RuntimeException("咨询师不存在");
        }
        
        Consultation consultation = new Consultation();
        consultation.setStudentId(student.getId());
        consultation.setTeacherId(teacher.getId());
        consultation.setAppointmentTime(request.getAppointmentTime());
        consultation.setConsultationType(parseConsultationType(request.getConsultationType()));
        consultation.setStatus(Consultation.ConsultationStatus.PENDING);
        consultation.setStudentDescription(request.getDescription());
        consultation.setAssessmentId(request.getAssessmentId());
        consultation.setCreatedTime(LocalDateTime.now());
        consultation.setUpdatedTime(LocalDateTime.now());
        
        consultationMapper.insert(consultation);
        log.info("学生 {} 创建咨询预约，教师: {}", studentUserId, request.getTeacherId());
        
        return convertToVO(consultation);
    }
    
    @Override
    @Transactional
    public void cancelAppointment(Long userId, Long consultationId) {
        Consultation consultation = consultationMapper.selectById(consultationId);
        if (consultation == null) {
            throw new RuntimeException("预约不存在");
        }
        
        // 验证权限（学生或教师都可以取消）
        Student student = getStudentByUserId(userId);
        Teacher teacher = getTeacherByUserId(userId);
        
        boolean isStudent = student != null && student.getId().equals(consultation.getStudentId());
        boolean isTeacher = teacher != null && teacher.getId().equals(consultation.getTeacherId());
        
        if (!isStudent && !isTeacher) {
            throw new RuntimeException("无权操作该预约");
        }
        
        if (consultation.getStatus() == Consultation.ConsultationStatus.COMPLETED) {
            throw new RuntimeException("已完成的咨询无法取消");
        }
        
        consultation.setStatus(Consultation.ConsultationStatus.CANCELLED);
        consultation.setUpdatedTime(LocalDateTime.now());
        consultationMapper.updateById(consultation);
        
        log.info("用户 {} 取消预约 {}", userId, consultationId);
    }
    
    @Override
    public List<ConsultationVO> getStudentAppointments(Long studentUserId, String status) {
        Student student = getStudentByUserId(studentUserId);
        if (student == null) {
            throw new RuntimeException("学生信息不存在");
        }
        
        LambdaQueryWrapper<Consultation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Consultation::getStudentId, student.getId())
               .orderByDesc(Consultation::getCreatedTime);
        
        if (StringUtils.hasText(status) && !"all".equalsIgnoreCase(status)) {
            wrapper.eq(Consultation::getStatus, parseStatus(status));
        }
        
        List<Consultation> consultations = consultationMapper.selectList(wrapper);
        return consultations.stream().map(this::convertToVO).collect(Collectors.toList());
    }
    
    @Override
    public ConsultationVO getAppointmentDetail(Long userId, Long consultationId) {
        Consultation consultation = consultationMapper.selectById(consultationId);
        if (consultation == null) {
            throw new RuntimeException("预约不存在");
        }
        
        // 验证权限
        Student student = getStudentByUserId(userId);
        Teacher teacher = getTeacherByUserId(userId);
        
        boolean isStudent = student != null && student.getId().equals(consultation.getStudentId());
        boolean isTeacher = teacher != null && teacher.getId().equals(consultation.getTeacherId());
        
        if (!isStudent && !isTeacher) {
            throw new RuntimeException("无权查看该预约");
        }
        
        return convertToVO(consultation);
    }
    
    @Override
    @Transactional
    public void submitRating(Long userId, Long consultationId, Integer rating) {
        Consultation consultation = consultationMapper.selectById(consultationId);
        if (consultation == null) {
            throw new RuntimeException("预约不存在");
        }
        
        Student student = getStudentByUserId(userId);
        if (student == null || !student.getId().equals(consultation.getStudentId())) {
            throw new RuntimeException("无权评价该咨询");
        }
        
        if (consultation.getStatus() != Consultation.ConsultationStatus.COMPLETED) {
            throw new RuntimeException("只能评价已完成的咨询");
        }
        
        consultation.setSatisfactionRating(rating);
        consultation.setUpdatedTime(LocalDateTime.now());
        consultationMapper.updateById(consultation);
        
        log.info("学生 {} 评价咨询 {}，评分: {}", userId, consultationId, rating);
    }
    
    @Override
    public List<ConsultationVO> getTeacherAppointments(Long teacherUserId, String status) {
        Teacher teacher = getTeacherByUserId(teacherUserId);
        if (teacher == null) {
            throw new RuntimeException("教师信息不存在");
        }
        
        LambdaQueryWrapper<Consultation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Consultation::getTeacherId, teacher.getId())
               .orderByDesc(Consultation::getCreatedTime);
        
        if (StringUtils.hasText(status) && !"all".equalsIgnoreCase(status)) {
            wrapper.eq(Consultation::getStatus, parseStatus(status));
        }
        
        List<Consultation> consultations = consultationMapper.selectList(wrapper);
        return consultations.stream().map(this::convertToVO).collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void confirmAppointment(Long teacherUserId, Long consultationId) {
        Consultation consultation = consultationMapper.selectById(consultationId);
        if (consultation == null) {
            throw new RuntimeException("预约不存在");
        }
        
        Teacher teacher = getTeacherByUserId(teacherUserId);
        if (teacher == null || !teacher.getId().equals(consultation.getTeacherId())) {
            throw new RuntimeException("无权操作该预约");
        }
        
        if (consultation.getStatus() != Consultation.ConsultationStatus.PENDING) {
            throw new RuntimeException("只能确认待确认的预约");
        }
        
        consultation.setStatus(Consultation.ConsultationStatus.CONFIRMED);
        consultation.setUpdatedTime(LocalDateTime.now());
        consultationMapper.updateById(consultation);
        
        log.info("教师 {} 确认预约 {}", teacherUserId, consultationId);
    }
    
    @Override
    @Transactional
    public void adjustAppointmentTime(Long teacherUserId, Long consultationId, LocalDateTime newTime) {
        Consultation consultation = consultationMapper.selectById(consultationId);
        if (consultation == null) {
            throw new RuntimeException("预约不存在");
        }
        
        Teacher teacher = getTeacherByUserId(teacherUserId);
        if (teacher == null || !teacher.getId().equals(consultation.getTeacherId())) {
            throw new RuntimeException("无权操作该预约");
        }
        
        consultation.setAppointmentTime(newTime);
        consultation.setUpdatedTime(LocalDateTime.now());
        consultationMapper.updateById(consultation);
        
        log.info("教师 {} 调整预约 {} 时间为 {}", teacherUserId, consultationId, newTime);
    }
    
    @Override
    @Transactional
    public void completeConsultation(Long teacherUserId, ConsultationRecordRequest request) {
        Consultation consultation = consultationMapper.selectById(request.getConsultationId());
        if (consultation == null) {
            throw new RuntimeException("预约不存在");
        }
        
        Teacher teacher = getTeacherByUserId(teacherUserId);
        if (teacher == null || !teacher.getId().equals(consultation.getTeacherId())) {
            throw new RuntimeException("无权操作该预约");
        }
        
        consultation.setStatus(Consultation.ConsultationStatus.COMPLETED);
        consultation.setConsultationRecord(request.getConsultationRecord());
        consultation.setInterventionPlan(request.getInterventionPlan());
        consultation.setTeacherNotes(request.getTeacherNotes());
        consultation.setUpdatedTime(LocalDateTime.now());
        consultationMapper.updateById(consultation);
        
        log.info("教师 {} 完成咨询 {}", teacherUserId, request.getConsultationId());
    }
    
    @Override
    public ConsultationStatsVO getTeacherStats(Long teacherUserId) {
        Teacher teacher = getTeacherByUserId(teacherUserId);
        if (teacher == null) {
            throw new RuntimeException("教师信息不存在");
        }
        
        ConsultationStatsVO stats = new ConsultationStatsVO();
        
        LambdaQueryWrapper<Consultation> baseWrapper = new LambdaQueryWrapper<>();
        baseWrapper.eq(Consultation::getTeacherId, teacher.getId());
        
        // 总数
        stats.setTotalConsultations(Math.toIntExact(consultationMapper.selectCount(baseWrapper)));
        
        // 各状态数量
        stats.setPendingCount(countByStatus(teacher.getId(), Consultation.ConsultationStatus.PENDING));
        stats.setConfirmedCount(countByStatus(teacher.getId(), Consultation.ConsultationStatus.CONFIRMED));
        stats.setCompletedCount(countByStatus(teacher.getId(), Consultation.ConsultationStatus.COMPLETED));
        stats.setCancelledCount(countByStatus(teacher.getId(), Consultation.ConsultationStatus.CANCELLED));
        
        // 平均评分
        LambdaQueryWrapper<Consultation> ratingWrapper = new LambdaQueryWrapper<>();
        ratingWrapper.eq(Consultation::getTeacherId, teacher.getId())
                    .isNotNull(Consultation::getSatisfactionRating);
        List<Consultation> ratedConsultations = consultationMapper.selectList(ratingWrapper);
        if (!ratedConsultations.isEmpty()) {
            double avgRating = ratedConsultations.stream()
                    .mapToInt(Consultation::getSatisfactionRating)
                    .average()
                    .orElse(0.0);
            stats.setAvgRating(Math.round(avgRating * 10) / 10.0);
        } else {
            stats.setAvgRating(0.0);
        }
        
        // 本月数量
        LocalDateTime monthStart = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LambdaQueryWrapper<Consultation> monthWrapper = new LambdaQueryWrapper<>();
        monthWrapper.eq(Consultation::getTeacherId, teacher.getId())
                   .ge(Consultation::getCreatedTime, monthStart);
        stats.setThisMonthCount(Math.toIntExact(consultationMapper.selectCount(monthWrapper)));
        
        // 本周数量
        LocalDateTime weekStart = LocalDateTime.now()
                .with(WeekFields.of(Locale.getDefault()).dayOfWeek(), 1)
                .withHour(0).withMinute(0).withSecond(0);
        LambdaQueryWrapper<Consultation> weekWrapper = new LambdaQueryWrapper<>();
        weekWrapper.eq(Consultation::getTeacherId, teacher.getId())
                  .ge(Consultation::getCreatedTime, weekStart);
        stats.setThisWeekCount(Math.toIntExact(consultationMapper.selectCount(weekWrapper)));
        
        return stats;
    }
    
    // ==================== 私有方法 ====================
    
    private ConsultationVO convertToVO(Consultation consultation) {
        ConsultationVO vo = new ConsultationVO();
        vo.setId(consultation.getId());
        vo.setAppointmentTime(consultation.getAppointmentTime());
        vo.setConsultationType(consultation.getConsultationType() != null ? 
                consultation.getConsultationType().name() : null);
        vo.setConsultationTypeText(getConsultationTypeText(consultation.getConsultationType()));
        vo.setStatus(consultation.getStatus() != null ? consultation.getStatus().name() : null);
        vo.setStatusText(getStatusText(consultation.getStatus()));
        vo.setStudentDescription(consultation.getStudentDescription());
        vo.setTeacherNotes(consultation.getTeacherNotes());
        vo.setConsultationRecord(consultation.getConsultationRecord());
        vo.setInterventionPlan(consultation.getInterventionPlan());
        vo.setSatisfactionRating(consultation.getSatisfactionRating());
        vo.setAssessmentId(consultation.getAssessmentId());
        vo.setCreatedTime(consultation.getCreatedTime());
        vo.setUpdatedTime(consultation.getUpdatedTime());
        
        // 学生信息
        Student student = studentMapper.selectById(consultation.getStudentId());
        if (student != null) {
            vo.setStudentId(student.getId());
            vo.setStudentUserId(student.getUserId());
            vo.setStudentNo(student.getStudentNo());
            vo.setStudentGrade(student.getGrade());
            vo.setStudentClassName(student.getClassName());
            
            User studentUser = userMapper.selectById(student.getUserId());
            if (studentUser != null) {
                vo.setStudentName(studentUser.getRealName());
                vo.setStudentPhone(maskPhone(studentUser.getPhone()));
            }
        }
        
        // 教师信息
        Teacher teacher = teacherMapper.selectById(consultation.getTeacherId());
        if (teacher != null) {
            vo.setTeacherId(teacher.getId());
            vo.setTeacherUserId(teacher.getUserId());
            vo.setTeacherTitle(teacher.getTitle());
            vo.setTeacherDepartment(teacher.getDepartment());
            vo.setTeacherSpecialization(teacher.getSpecialization());
            
            User teacherUser = userMapper.selectById(teacher.getUserId());
            if (teacherUser != null) {
                vo.setTeacherName(teacherUser.getRealName());
            }
        }
        
        // 关联测评
        if (consultation.getAssessmentId() != null) {
            Assessment assessment = assessmentMapper.selectById(consultation.getAssessmentId());
            if (assessment != null) {
                Scale scale = scaleMapper.selectById(assessment.getScaleId());
                if (scale != null) {
                    vo.setAssessmentScaleName(scale.getName());
                }
                vo.setAssessmentRiskLevel(assessment.getRiskLevel() != null ? 
                        assessment.getRiskLevel().name() : null);
            }
        }
        
        return vo;
    }
    
    private Student getStudentByUserId(Long userId) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getUserId, userId);
        return studentMapper.selectOne(wrapper);
    }
    
    private Teacher getTeacherByUserId(Long userId) {
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Teacher::getUserId, userId);
        return teacherMapper.selectOne(wrapper);
    }
    
    private Integer countByStatus(Long teacherId, Consultation.ConsultationStatus status) {
        LambdaQueryWrapper<Consultation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Consultation::getTeacherId, teacherId)
               .eq(Consultation::getStatus, status);
        return Math.toIntExact(consultationMapper.selectCount(wrapper));
    }
    
    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) return phone;
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
    
    private Consultation.ConsultationType parseConsultationType(String type) {
        if (type == null) return Consultation.ConsultationType.OFFLINE;
        try {
            return Consultation.ConsultationType.valueOf(type.toUpperCase());
        } catch (Exception e) {
            return Consultation.ConsultationType.OFFLINE;
        }
    }
    
    private Consultation.ConsultationStatus parseStatus(String status) {
        if (status == null) return null;
        try {
            return Consultation.ConsultationStatus.valueOf(status.toUpperCase());
        } catch (Exception e) {
            return null;
        }
    }
    
    private String getConsultationTypeText(Consultation.ConsultationType type) {
        if (type == null) return "未知";
        switch (type) {
            case ONLINE: return "线上咨询";
            case OFFLINE: return "线下咨询";
            default: return "未知";
        }
    }
    
    private String getStatusText(Consultation.ConsultationStatus status) {
        if (status == null) return "未知";
        switch (status) {
            case PENDING: return "待确认";
            case CONFIRMED: return "已确认";
            case COMPLETED: return "已完成";
            case CANCELLED: return "已取消";
            default: return "未知";
        }
    }
}
