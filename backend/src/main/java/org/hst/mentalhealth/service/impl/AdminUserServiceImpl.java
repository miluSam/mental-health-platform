package org.hst.mentalhealth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.common.PageResult;
import org.hst.mentalhealth.dto.CreateUserRequest;
import org.hst.mentalhealth.dto.UserQueryRequest;
import org.hst.mentalhealth.dto.UserVO;
import org.hst.mentalhealth.entity.Student;
import org.hst.mentalhealth.entity.Teacher;
import org.hst.mentalhealth.entity.User;
import org.hst.mentalhealth.mapper.StudentMapper;
import org.hst.mentalhealth.mapper.TeacherMapper;
import org.hst.mentalhealth.mapper.UserMapper;
import org.hst.mentalhealth.service.AdminUserService;
import org.hst.mentalhealth.service.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 管理员用户管理服务实现
 */
@Service
@RequiredArgsConstructor
public class AdminUserServiceImpl implements AdminUserService {
    
    private final UserMapper userMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;
    
    private static final String DEFAULT_PASSWORD = "123456";
    
    @Override
    public PageResult<UserVO> getUserList(UserQueryRequest request) {
        Page<User> page = new Page<>(request.getPage(), request.getSize());
        
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (request.getUserType() != null) {
            wrapper.eq(User::getUserType, request.getUserType());
        }
        if (request.getStatus() != null) {
            wrapper.eq(User::getStatus, request.getStatus());
        }
        if (StringUtils.hasText(request.getKeyword())) {
            wrapper.and(w -> w.like(User::getUsername, request.getKeyword())
                    .or().like(User::getRealName, request.getKeyword())
                    .or().like(User::getPhone, request.getKeyword()));
        }
        wrapper.orderByDesc(User::getCreatedTime);
        
        Page<User> userPage = userMapper.selectPage(page, wrapper);
        List<UserVO> voList = userPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(userPage, voList);
    }
    
    @Override
    public UserVO getUserDetail(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        return convertToVO(user);
    }
    
    @Override
    @Transactional
    public UserVO createUser(CreateUserRequest request) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<User> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(User::getUsername, request.getUsername());
        if (userMapper.selectCount(checkWrapper) > 0) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 创建用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(
            StringUtils.hasText(request.getPassword()) ? request.getPassword() : DEFAULT_PASSWORD));
        user.setRealName(request.getRealName());
        user.setUserType(User.UserType.valueOf(request.getUserType()));
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setStatus(User.UserStatus.ACTIVE);
        userMapper.insert(user);
        
        // 根据用户类型创建关联信息
        if ("STUDENT".equals(request.getUserType())) {
            Student student = new Student();
            student.setUserId(user.getId());
            student.setStudentNo(request.getStudentNo());
            student.setGrade(request.getGrade());
            student.setCollege(request.getCollege());
            student.setMajor(request.getMajor());
            student.setClassName(request.getClassName());
            studentMapper.insert(student);
        } else if ("TEACHER".equals(request.getUserType())) {
            Teacher teacher = new Teacher();
            teacher.setUserId(user.getId());
            teacher.setTeacherNo(request.getTeacherNo());
            teacher.setTitle(request.getTitle());
            teacher.setDepartment(request.getDepartment());
            teacher.setIsCounselor(request.getIsCounselor() != null ? request.getIsCounselor() : false);
            teacherMapper.insert(teacher);
        }
        
        return convertToVO(user);
    }
    
    @Override
    public void resetPassword(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
        userMapper.updateById(user);
        
        // 使用户token失效，强制重新登录
        authService.invalidateUserToken(userId);
    }
    
    @Override
    public void updateUserStatus(Long userId, User.UserStatus status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }
    
    @Override
    public List<UserVO> exportUsers(UserQueryRequest request) {
        request.setPage(1);
        request.setSize(Integer.MAX_VALUE);
        return getUserList(request).getRecords();
    }
    
    @Override
    public Long countUsers(User.UserType userType) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (userType != null) {
            wrapper.eq(User::getUserType, userType);
        }
        return userMapper.selectCount(wrapper);
    }
    
    @Override
    @Transactional
    public void deleteUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 不允许删除管理员
        if (user.getUserType() == User.UserType.ADMIN) {
            throw new RuntimeException("不能删除管理员账户");
        }
        
        // 使用户token失效
        authService.invalidateUserToken(userId);
        
        // 删除关联的学生/教师信息
        if (user.getUserType() == User.UserType.STUDENT) {
            studentMapper.delete(new LambdaQueryWrapper<Student>().eq(Student::getUserId, userId));
        } else if (user.getUserType() == User.UserType.TEACHER) {
            teacherMapper.delete(new LambdaQueryWrapper<Teacher>().eq(Teacher::getUserId, userId));
        }
        
        // 删除用户
        userMapper.deleteById(userId);
    }
    
    private UserVO convertToVO(User user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setUserType(user.getUserType());
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setStatus(user.getStatus());
        vo.setLastLoginTime(user.getLastLoginTime());
        vo.setCreatedTime(user.getCreatedTime());
        
        if (user.getUserType() == User.UserType.STUDENT) {
            Student student = studentMapper.selectOne(
                    new LambdaQueryWrapper<Student>().eq(Student::getUserId, user.getId()));
            if (student != null) {
                vo.setStudentNo(student.getStudentNo());
                vo.setGrade(student.getGrade());
                vo.setMajor(student.getMajor());
                vo.setCollege(student.getCollege());
                vo.setClassName(student.getClassName());
            }
        } else if (user.getUserType() == User.UserType.TEACHER) {
            Teacher teacher = teacherMapper.selectOne(
                    new LambdaQueryWrapper<Teacher>().eq(Teacher::getUserId, user.getId()));
            if (teacher != null) {
                vo.setTeacherNo(teacher.getTeacherNo());
                vo.setTitle(teacher.getTitle());
                vo.setDepartment(teacher.getDepartment());
                vo.setIsCounselor(teacher.getIsCounselor());
            }
        }
        
        return vo;
    }
}
