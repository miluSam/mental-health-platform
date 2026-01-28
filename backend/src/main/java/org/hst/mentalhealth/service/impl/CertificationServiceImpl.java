package org.hst.mentalhealth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.common.PageResult;
import org.hst.mentalhealth.dto.CertificationDTO;
import org.hst.mentalhealth.entity.CounselorCertification;
import org.hst.mentalhealth.entity.Teacher;
import org.hst.mentalhealth.entity.User;
import org.hst.mentalhealth.mapper.CounselorCertificationMapper;
import org.hst.mentalhealth.mapper.TeacherMapper;
import org.hst.mentalhealth.mapper.UserMapper;
import org.hst.mentalhealth.service.CertificationService;
import org.hst.mentalhealth.service.MessageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CertificationServiceImpl implements CertificationService {
    
    private final CounselorCertificationMapper certificationMapper;
    private final TeacherMapper teacherMapper;
    private final UserMapper userMapper;
    private final MessageService messageService;
    private final ObjectMapper objectMapper;
    
    @Override
    @Transactional
    public void submitApplication(Long userId, CertificationDTO.ApplyRequest request) {
        // 获取教师信息
        LambdaQueryWrapper<Teacher> teacherQuery = new LambdaQueryWrapper<>();
        teacherQuery.eq(Teacher::getUserId, userId);
        Teacher teacher = teacherMapper.selectOne(teacherQuery);
        
        if (teacher == null) {
            throw new RuntimeException("教师信息不存在");
        }
        
        // 检查是否有待审核的同类型申请
        LambdaQueryWrapper<CounselorCertification> checkQuery = new LambdaQueryWrapper<>();
        checkQuery.eq(CounselorCertification::getTeacherId, teacher.getId())
                  .eq(CounselorCertification::getCertificationType, 
                      CounselorCertification.CertificationType.valueOf(request.getCertificationType()))
                  .eq(CounselorCertification::getStatus, CounselorCertification.CertificationStatus.PENDING);
        
        if (certificationMapper.selectCount(checkQuery) > 0) {
            throw new RuntimeException("您已有待审核的同类型申请，请等待审核结果");
        }
        
        // 创建申请
        CounselorCertification certification = new CounselorCertification();
        certification.setTeacherId(teacher.getId());
        certification.setUserId(userId);
        certification.setCertificationType(
            CounselorCertification.CertificationType.valueOf(request.getCertificationType()));
        certification.setCertificateName(request.getCertificateName());
        certification.setCertificateNo(request.getCertificateNo());
        certification.setIssuingAuthority(request.getIssuingAuthority());
        certification.setIssueDate(request.getIssueDate());
        certification.setExpiryDate(request.getExpiryDate());
        certification.setCertificateImage(request.getCertificateImage());
        certification.setIdCardFront(request.getIdCardFront());
        certification.setIdCardBack(request.getIdCardBack());
        certification.setApplicationReason(request.getApplicationReason());
        certification.setStatus(CounselorCertification.CertificationStatus.PENDING);
        certification.setCreatedTime(LocalDateTime.now());
        certification.setUpdatedTime(LocalDateTime.now());
        
        // 处理附加材料
        if (request.getAdditionalMaterials() != null && !request.getAdditionalMaterials().isEmpty()) {
            try {
                certification.setAdditionalMaterials(
                    objectMapper.writeValueAsString(request.getAdditionalMaterials()));
            } catch (JsonProcessingException e) {
                log.error("序列化附加材料失败", e);
            }
        }
        
        certificationMapper.insert(certification);
        log.info("教师 {} 提交了{}申请", userId, request.getCertificationType());
    }
    
    @Override
    public List<CertificationDTO.CertificationVO> getMyApplications(Long userId) {
        LambdaQueryWrapper<CounselorCertification> query = new LambdaQueryWrapper<>();
        query.eq(CounselorCertification::getUserId, userId)
             .orderByDesc(CounselorCertification::getCreatedTime);
        
        List<CounselorCertification> certifications = certificationMapper.selectList(query);
        return certifications.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public CertificationDTO.CertificationVO getApplicationDetail(Long certificationId) {
        CounselorCertification certification = certificationMapper.selectById(certificationId);
        if (certification == null) {
            throw new RuntimeException("申请不存在");
        }
        return convertToVO(certification);
    }
    
    @Override
    public PageResult<CertificationDTO.CertificationVO> getApplicationList(CertificationDTO.QueryRequest request) {
        Page<CounselorCertification> page = new Page<>(request.getPage(), request.getSize());
        
        LambdaQueryWrapper<CounselorCertification> query = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(request.getStatus())) {
            query.eq(CounselorCertification::getStatus, 
                CounselorCertification.CertificationStatus.valueOf(request.getStatus()));
        }
        
        if (StringUtils.hasText(request.getCertificationType())) {
            query.eq(CounselorCertification::getCertificationType,
                CounselorCertification.CertificationType.valueOf(request.getCertificationType()));
        }
        
        query.orderByDesc(CounselorCertification::getCreatedTime);
        
        Page<CounselorCertification> resultPage = certificationMapper.selectPage(page, query);
        
        List<CertificationDTO.CertificationVO> voList = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        // 如果有关键词搜索，在内存中过滤（因为需要关联查询教师姓名）
        if (StringUtils.hasText(request.getKeyword())) {
            String keyword = request.getKeyword().toLowerCase();
            voList = voList.stream()
                    .filter(vo -> (vo.getTeacherName() != null && vo.getTeacherName().toLowerCase().contains(keyword))
                            || (vo.getTeacherNo() != null && vo.getTeacherNo().toLowerCase().contains(keyword))
                            || (vo.getCertificateName() != null && vo.getCertificateName().toLowerCase().contains(keyword)))
                    .collect(Collectors.toList());
        }
        
        return PageResult.of(resultPage, voList);
    }
    
    @Override
    @Transactional
    public void reviewApplication(Long reviewerId, CertificationDTO.ReviewRequest request) {
        CounselorCertification certification = certificationMapper.selectById(request.getCertificationId());
        if (certification == null) {
            throw new RuntimeException("申请不存在");
        }
        
        if (certification.getStatus() != CounselorCertification.CertificationStatus.PENDING) {
            throw new RuntimeException("该申请已审核，不能重复审核");
        }
        
        // 更新审核状态
        certification.setStatus(request.getApproved() 
            ? CounselorCertification.CertificationStatus.APPROVED 
            : CounselorCertification.CertificationStatus.REJECTED);
        certification.setReviewerId(reviewerId);
        certification.setReviewTime(LocalDateTime.now());
        certification.setReviewComment(request.getReviewComment());
        certification.setUpdatedTime(LocalDateTime.now());
        
        certificationMapper.updateById(certification);
        
        // 如果是心理咨询师认证通过，更新教师的isCounselor字段
        if (request.getApproved() && 
            certification.getCertificationType() == CounselorCertification.CertificationType.COUNSELOR) {
            Teacher teacher = teacherMapper.selectById(certification.getTeacherId());
            if (teacher != null) {
                teacher.setIsCounselor(true);
                teacher.setUpdatedTime(LocalDateTime.now());
                teacherMapper.updateById(teacher);
                log.info("教师 {} 已认证为心理咨询师", teacher.getId());
            }
        }
        
        // 发送通知给申请人
        String title = request.getApproved() ? "认证申请已通过" : "认证申请未通过";
        String content = request.getApproved() 
            ? String.format("您的%s申请已通过审核。", 
                CertificationDTO.CertificationVO.getCertificationTypeText(certification.getCertificationType()))
            : String.format("您的%s申请未通过审核。原因：%s", 
                CertificationDTO.CertificationVO.getCertificationTypeText(certification.getCertificationType()),
                request.getReviewComment() != null ? request.getReviewComment() : "未说明");
        
        messageService.sendSystemMessage(certification.getUserId(), title, content);
        
        log.info("管理员 {} 审核了认证申请 {}，结果：{}", reviewerId, request.getCertificationId(), 
            request.getApproved() ? "通过" : "拒绝");
    }
    
    @Override
    public Long getPendingCount() {
        LambdaQueryWrapper<CounselorCertification> query = new LambdaQueryWrapper<>();
        query.eq(CounselorCertification::getStatus, CounselorCertification.CertificationStatus.PENDING);
        return certificationMapper.selectCount(query);
    }
    
    @Override
    public List<CertificationDTO.CertificationVO> getApprovedCertifications(Long userId) {
        LambdaQueryWrapper<CounselorCertification> query = new LambdaQueryWrapper<>();
        query.eq(CounselorCertification::getUserId, userId)
             .eq(CounselorCertification::getStatus, CounselorCertification.CertificationStatus.APPROVED)
             .orderByDesc(CounselorCertification::getReviewTime);
        
        List<CounselorCertification> certifications = certificationMapper.selectList(query);
        return certifications.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    private CertificationDTO.CertificationVO convertToVO(CounselorCertification certification) {
        CertificationDTO.CertificationVO vo = new CertificationDTO.CertificationVO();
        vo.setId(certification.getId());
        vo.setTeacherId(certification.getTeacherId());
        vo.setUserId(certification.getUserId());
        vo.setCertificationType(certification.getCertificationType().name());
        vo.setCertificationTypeText(
            CertificationDTO.CertificationVO.getCertificationTypeText(certification.getCertificationType()));
        vo.setCertificateName(certification.getCertificateName());
        vo.setCertificateNo(certification.getCertificateNo());
        vo.setIssuingAuthority(certification.getIssuingAuthority());
        vo.setIssueDate(certification.getIssueDate());
        vo.setExpiryDate(certification.getExpiryDate());
        vo.setCertificateImage(certification.getCertificateImage());
        vo.setIdCardFront(certification.getIdCardFront());
        vo.setIdCardBack(certification.getIdCardBack());
        vo.setApplicationReason(certification.getApplicationReason());
        vo.setStatus(certification.getStatus().name());
        vo.setStatusText(CertificationDTO.CertificationVO.getStatusText(certification.getStatus()));
        vo.setReviewerId(certification.getReviewerId());
        vo.setReviewTime(certification.getReviewTime());
        vo.setReviewComment(certification.getReviewComment());
        vo.setCreatedTime(certification.getCreatedTime());
        
        // 解析附加材料
        if (StringUtils.hasText(certification.getAdditionalMaterials())) {
            try {
                vo.setAdditionalMaterials(
                    objectMapper.readValue(certification.getAdditionalMaterials(), 
                        new TypeReference<List<String>>() {}));
            } catch (JsonProcessingException e) {
                vo.setAdditionalMaterials(new ArrayList<>());
            }
        }
        
        // 获取教师信息
        Teacher teacher = teacherMapper.selectById(certification.getTeacherId());
        if (teacher != null) {
            vo.setTeacherNo(teacher.getTeacherNo());
            vo.setDepartment(teacher.getDepartment());
            
            User user = userMapper.selectById(teacher.getUserId());
            if (user != null) {
                vo.setTeacherName(user.getRealName());
            }
        }
        
        // 获取审核人信息
        if (certification.getReviewerId() != null) {
            User reviewer = userMapper.selectById(certification.getReviewerId());
            if (reviewer != null) {
                vo.setReviewerName(reviewer.getRealName());
            }
        }
        
        return vo;
    }
}
