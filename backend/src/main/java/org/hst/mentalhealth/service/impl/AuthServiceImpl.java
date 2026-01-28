package org.hst.mentalhealth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.dto.*;
import org.hst.mentalhealth.entity.Student;
import org.hst.mentalhealth.entity.Teacher;
import org.hst.mentalhealth.entity.User;
import org.hst.mentalhealth.mapper.StudentMapper;
import org.hst.mentalhealth.mapper.TeacherMapper;
import org.hst.mentalhealth.mapper.UserMapper;
import org.hst.mentalhealth.service.AuthService;
import org.hst.mentalhealth.util.JwtUtil;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    
    private final UserMapper userMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RedisTemplate<String, Object> redisTemplate;
    
    @Override
    public LoginResponse login(LoginRequest request) {
        User user = null;
        
        // 先尝试用 username 查询
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, request.getUsername())
                   .eq(User::getUserType, request.getUserType())
                   .eq(User::getStatus, User.UserStatus.ACTIVE);
        
        user = userMapper.selectOne(queryWrapper);
        
        // 如果是学生且用 username 找不到，尝试用学号查找
        if (user == null && "STUDENT".equals(request.getUserType())) {
            LambdaQueryWrapper<Student> studentQuery = new LambdaQueryWrapper<>();
            studentQuery.eq(Student::getStudentNo, request.getUsername());
            Student student = studentMapper.selectOne(studentQuery);
            
            if (student != null) {
                LambdaQueryWrapper<User> userByIdQuery = new LambdaQueryWrapper<>();
                userByIdQuery.eq(User::getId, student.getUserId())
                            .eq(User::getUserType, request.getUserType())
                            .eq(User::getStatus, User.UserStatus.ACTIVE);
                user = userMapper.selectOne(userByIdQuery);
            }
        }
        
        // 如果是教师且用 username 找不到，尝试用工号查找
        if (user == null && "TEACHER".equals(request.getUserType())) {
            LambdaQueryWrapper<Teacher> teacherQuery = new LambdaQueryWrapper<>();
            teacherQuery.eq(Teacher::getTeacherNo, request.getUsername());
            Teacher teacher = teacherMapper.selectOne(teacherQuery);
            
            if (teacher != null) {
                LambdaQueryWrapper<User> userByIdQuery = new LambdaQueryWrapper<>();
                userByIdQuery.eq(User::getId, teacher.getUserId())
                            .eq(User::getUserType, request.getUserType())
                            .eq(User::getStatus, User.UserStatus.ACTIVE);
                user = userMapper.selectOne(userByIdQuery);
            }
        }
        
        if (user == null) {
            throw new RuntimeException("用户不存在或已被禁用");
        }
        
        // 验证密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        
        // 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);
        
        // 生成token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getUserType().name());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername());
        
        // 将token存储到Redis
        String tokenKey = "token:" + user.getId();
        redisTemplate.opsForValue().set(tokenKey, token, 2, TimeUnit.HOURS);
        
        String refreshTokenKey = "refresh_token:" + user.getId();
        redisTemplate.opsForValue().set(refreshTokenKey, refreshToken, 7, TimeUnit.DAYS);
        
        // 构建响应
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setRefreshToken(refreshToken);
        response.setExpiresIn(7200L); // 2小时
        
        // 构建用户信息
        LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo();
        userInfo.setId(user.getId());
        userInfo.setUsername(user.getUsername());
        userInfo.setRealName(user.getRealName());
        userInfo.setUserType(user.getUserType());
        userInfo.setEmail(user.getEmail());
        userInfo.setPhone(user.getPhone());
        userInfo.setLastLoginTime(user.getLastLoginTime());
        
        // 设置权限
        List<String> permissions = getPermissionsByUserType(user.getUserType());
        userInfo.setPermissions(permissions);
        
        // 根据用户类型设置详细信息
        if (user.getUserType() == User.UserType.STUDENT) {
            Student student = studentMapper.selectOne(
                new LambdaQueryWrapper<Student>().eq(Student::getUserId, user.getId())
            );
            if (student != null) {
                LoginResponse.StudentInfo studentInfo = new LoginResponse.StudentInfo();
                studentInfo.setStudentNo(student.getStudentNo());
                studentInfo.setGrade(student.getGrade());
                studentInfo.setMajor(student.getMajor());
                studentInfo.setCollege(student.getCollege());
                studentInfo.setClassName(student.getClassName());
                studentInfo.setEmergencyContact(student.getEmergencyContact());
                studentInfo.setEmergencyPhone(student.getEmergencyPhone());
                userInfo.setStudentInfo(studentInfo);
            }
        } else if (user.getUserType() == User.UserType.TEACHER) {
            Teacher teacher = teacherMapper.selectOne(
                new LambdaQueryWrapper<Teacher>().eq(Teacher::getUserId, user.getId())
            );
            if (teacher != null) {
                LoginResponse.TeacherInfo teacherInfo = new LoginResponse.TeacherInfo();
                teacherInfo.setTeacherNo(teacher.getTeacherNo());
                teacherInfo.setTitle(teacher.getTitle());
                teacherInfo.setDepartment(teacher.getDepartment());
                teacherInfo.setSpecialization(teacher.getSpecialization());
                teacherInfo.setConsultationAreas(teacher.getConsultationAreas());
                teacherInfo.setIsCounselor(teacher.getIsCounselor());
                userInfo.setTeacherInfo(teacherInfo);
            }
        }
        
        response.setUserInfo(userInfo);
        
        log.info("用户登录成功: {}", user.getUsername());
        return response;
    }
    
    @Override
    @Transactional
    public void registerStudent(StudentRegisterRequest request) {
        // 检查学号是否已存在
        LambdaQueryWrapper<User> userQueryWrapper = new LambdaQueryWrapper<>();
        userQueryWrapper.eq(User::getUsername, request.getStudentNo());
        if (userMapper.selectCount(userQueryWrapper) > 0) {
            throw new RuntimeException("学号已存在");
        }
        
        LambdaQueryWrapper<Student> studentQueryWrapper = new LambdaQueryWrapper<>();
        studentQueryWrapper.eq(Student::getStudentNo, request.getStudentNo());
        if (studentMapper.selectCount(studentQueryWrapper) > 0) {
            throw new RuntimeException("学号已存在");
        }
        
        // 创建用户
        User user = new User();
        user.setUsername(request.getStudentNo());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setUserType(User.UserType.STUDENT);
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setStatus(User.UserStatus.ACTIVE);
        user.setCreatedTime(LocalDateTime.now());
        user.setUpdatedTime(LocalDateTime.now());
        
        userMapper.insert(user);
        
        // 创建学生信息
        Student student = new Student();
        student.setUserId(user.getId());
        student.setStudentNo(request.getStudentNo());
        student.setGrade(request.getGrade());
        student.setMajor(request.getMajor());
        student.setCollege(request.getCollege());
        student.setClassName(request.getClassName());
        student.setEmergencyContact(request.getEmergencyContact());
        student.setEmergencyPhone(request.getEmergencyPhone());
        student.setCreatedTime(LocalDateTime.now());
        student.setUpdatedTime(LocalDateTime.now());
        
        studentMapper.insert(student);
        
        log.info("学生注册成功: {}", request.getStudentNo());
    }
    
    @Override
    @Transactional
    public void registerTeacher(TeacherRegisterRequest request) {
        // 检查工号是否已存在
        LambdaQueryWrapper<User> userQueryWrapper = new LambdaQueryWrapper<>();
        userQueryWrapper.eq(User::getUsername, request.getTeacherNo());
        if (userMapper.selectCount(userQueryWrapper) > 0) {
            throw new RuntimeException("工号已存在");
        }
        
        LambdaQueryWrapper<Teacher> teacherQueryWrapper = new LambdaQueryWrapper<>();
        teacherQueryWrapper.eq(Teacher::getTeacherNo, request.getTeacherNo());
        if (teacherMapper.selectCount(teacherQueryWrapper) > 0) {
            throw new RuntimeException("工号已存在");
        }
        
        // 创建用户
        User user = new User();
        user.setUsername(request.getTeacherNo());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setUserType(User.UserType.TEACHER);
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setStatus(User.UserStatus.ACTIVE);
        user.setCreatedTime(LocalDateTime.now());
        user.setUpdatedTime(LocalDateTime.now());
        
        userMapper.insert(user);
        
        // 创建教师信息
        Teacher teacher = new Teacher();
        teacher.setUserId(user.getId());
        teacher.setTeacherNo(request.getTeacherNo());
        teacher.setTitle(request.getTitle());
        teacher.setDepartment(request.getDepartment());
        teacher.setSpecialization(request.getSpecialization());
        teacher.setConsultationAreas(request.getConsultationAreas());
        teacher.setIsCounselor(false); // 默认不是咨询师，需要认证
        teacher.setCreatedTime(LocalDateTime.now());
        teacher.setUpdatedTime(LocalDateTime.now());
        
        teacherMapper.insert(teacher);
        
        log.info("教师注册成功: {}", request.getTeacherNo());
    }
    
    @Override
    public LoginResponse refreshToken(String refreshToken) {
        try {
            String username = jwtUtil.getUsernameFromToken(refreshToken);
            Long userId = jwtUtil.getUserIdFromToken(refreshToken);
            
            // 验证refresh token是否在Redis中存在
            String refreshTokenKey = "refresh_token:" + userId;
            String storedRefreshToken = (String) redisTemplate.opsForValue().get(refreshTokenKey);
            
            if (storedRefreshToken == null || !storedRefreshToken.equals(refreshToken)) {
                throw new RuntimeException("刷新令牌无效");
            }
            
            // 查询用户信息
            User user = userMapper.selectById(userId);
            if (user == null || user.getStatus() != User.UserStatus.ACTIVE) {
                throw new RuntimeException("用户不存在或已被禁用");
            }
            
            // 生成新的token
            String newToken = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getUserType().name());
            String newRefreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername());
            
            // 更新Redis中的token
            String tokenKey = "token:" + user.getId();
            redisTemplate.opsForValue().set(tokenKey, newToken, 2, TimeUnit.HOURS);
            redisTemplate.opsForValue().set(refreshTokenKey, newRefreshToken, 7, TimeUnit.DAYS);
            
            // 构建响应
            LoginResponse response = new LoginResponse();
            response.setToken(newToken);
            response.setRefreshToken(newRefreshToken);
            response.setExpiresIn(7200L);
            
            return response;
            
        } catch (Exception e) {
            log.error("刷新token失败: {}", e.getMessage());
            throw new RuntimeException("刷新令牌无效");
        }
    }
    
    @Override
    public void logout(String token) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(token);
            invalidateUserToken(userId);
            log.info("用户登出成功: {}", userId);
        } catch (Exception e) {
            log.error("登出失败: {}", e.getMessage());
        }
    }
    
    @Override
    public void invalidateUserToken(Long userId) {
        try {
            // 从Redis中删除token
            String tokenKey = "token:" + userId;
            String refreshTokenKey = "refresh_token:" + userId;
            
            redisTemplate.delete(tokenKey);
            redisTemplate.delete(refreshTokenKey);
            
            log.info("已使用户 {} 的token失效", userId);
        } catch (Exception e) {
            log.error("使token失效失败: {}", e.getMessage());
        }
    }
    
    /**
     * 根据用户类型获取权限列表
     */
    private List<String> getPermissionsByUserType(User.UserType userType) {
        List<String> permissions = new ArrayList<>();
        
        switch (userType) {
            case STUDENT:
                permissions.add("assessment:view");
                permissions.add("assessment:take");
                permissions.add("report:view");
                permissions.add("consultation:book");
                permissions.add("feedback:submit");
                permissions.add("resource:view");
                break;
                
            case TEACHER:
                permissions.add("student:view");
                permissions.add("student:manage");
                permissions.add("assessment:manage");
                permissions.add("consultation:manage");
                permissions.add("report:view");
                permissions.add("data:analyze");
                permissions.add("message:send");
                break;
                
            case ADMIN:
                permissions.add("user:manage");
                permissions.add("scale:manage");
                permissions.add("system:manage");
                permissions.add("data:export");
                permissions.add("config:manage");
                break;
        }
        
        return permissions;
    }
}