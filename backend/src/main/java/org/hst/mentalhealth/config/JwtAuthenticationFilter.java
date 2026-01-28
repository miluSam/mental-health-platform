package org.hst.mentalhealth.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hst.mentalhealth.entity.User;
import org.hst.mentalhealth.mapper.UserMapper;
import org.hst.mentalhealth.util.JwtUtil;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * JWT认证过滤器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        // 跳过WebSocket握手请求
        String upgradeHeader = request.getHeader("Upgrade");
        String requestUri = request.getRequestURI();
        if ("websocket".equalsIgnoreCase(upgradeHeader) || requestUri.startsWith("/ws")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        String token = extractToken(request);
        
        if (StringUtils.hasText(token)) {
            try {
                if (jwtUtil.validateToken(token)) {
                    Long userId = jwtUtil.getUserIdFromToken(token);
                    
                    // 检查Redis中是否存在该用户的token（用于支持踢出登录功能）
                    String tokenKey = "token:" + userId;
                    Object storedToken = redisTemplate.opsForValue().get(tokenKey);
                    if (storedToken == null) {
                        // Redis中没有token，说明用户已被踢出
                        log.debug("用户 {} 的token已失效（被踢出）", userId);
                        filterChain.doFilter(request, response);
                        return;
                    }
                    
                    User user = userMapper.selectById(userId);
                    
                    if (user != null && user.getStatus() == User.UserStatus.ACTIVE) {
                        // 根据用户类型设置角色
                        String role = "ROLE_" + user.getUserType().name();
                        List<SimpleGrantedAuthority> authorities = 
                            Collections.singletonList(new SimpleGrantedAuthority(role));
                        
                        // principal 设置为用户ID字符串，方便Controller获取
                        UsernamePasswordAuthenticationToken authentication = 
                            new UsernamePasswordAuthenticationToken(String.valueOf(user.getId()), null, authorities);
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
            } catch (Exception e) {
                log.debug("JWT认证失败: {}", e.getMessage());
            }
        }
        
        filterChain.doFilter(request, response);
    }
    
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
