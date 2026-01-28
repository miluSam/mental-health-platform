package org.hst.mentalhealth.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.hst.mentalhealth.common.Result;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

/**
 * Spring Security配置
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final ObjectMapper objectMapper;
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 禁用CSRF
            .csrf(csrf -> csrf.disable())
            
            // 配置CORS
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            
            // 配置会话管理
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            
            // 配置异常处理
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(authenticationEntryPoint())
                .accessDeniedHandler(accessDeniedHandler())
            )
            
            // 配置请求授权
            .authorizeHttpRequests(authz -> authz
                // 允许认证相关接口
                .requestMatchers("/auth/**").permitAll()
                // 允许公开接口（系统配置等）
                .requestMatchers("/public/**").permitAll()
                // 允许静态资源和上传文件访问
                .requestMatchers("/static/**", "/uploads/**").permitAll()
                // 允许Swagger文档
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                // 允许下载模板（不需要认证）
                .requestMatchers("/scale/import/template").permitAll()
                // WebSocket端点 - 必须放在前面
                .requestMatchers("/ws", "/ws/**").permitAll()
                // 文件上传 - 所有已认证用户可以访问
                .requestMatchers("/upload/**").authenticated()
                // 用户个人中心 - 所有已认证用户可以访问
                .requestMatchers("/user/**").authenticated()
                // 量表导入 - ADMIN和TEACHER可以访问
                .requestMatchers("/scale/import/**").hasAnyRole("ADMIN", "TEACHER")
                // 管理员接口 - 只有ADMIN角色可以访问
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // 教师接口 - ADMIN和TEACHER可以访问
                .requestMatchers("/teacher/**").hasAnyRole("ADMIN", "TEACHER")
                // 学生接口 - ADMIN、TEACHER和STUDENT可以访问
                .requestMatchers("/student/**").hasAnyRole("ADMIN", "TEACHER", "STUDENT")
                // 公共接口 - 所有已认证用户可以访问
                .requestMatchers("/scales/**", "/resources/**", "/help-contacts/**", "/chat/**").authenticated()
                // 消息通知 - 所有已认证用户可以访问
                .requestMatchers("/messages/**").authenticated()
                // 其他请求需要认证
                .anyRequest().authenticated()
            )
            
            // 添加JWT过滤器
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
            
        return http.build();
    }
    
    /**
     * 认证入口点 - 处理未认证请求
     */
    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return (request, response, authException) -> {
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.setStatus(401);
            
            Result<String> result = Result.error(401, "未登录或登录已过期，请重新登录");
            response.getWriter().write(objectMapper.writeValueAsString(result));
        };
    }
    
    /**
     * 访问拒绝处理器 - 处理权限不足请求
     */
    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, accessDeniedException) -> {
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.setStatus(403);
            
            Result<String> result = Result.error(403, "权限不足，无法访问该资源");
            response.getWriter().write(objectMapper.writeValueAsString(result));
        };
    }
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
