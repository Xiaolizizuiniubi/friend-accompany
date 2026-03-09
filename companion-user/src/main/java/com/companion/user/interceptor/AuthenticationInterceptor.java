package com.companion.user.interceptor;

import com.companion.common.jwt.JwtUtil;
import com.companion.common.util.UserContext;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * JWT认证拦截器
 * 从请求头中获取token，验证并提取用户信息，存储到ThreadLocal
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthenticationInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取请求头中的Authorization token
        String authHeader = request.getHeader("Authorization");

        // 如果没有token，允许通过（某些接口不需要认证，如注册、登录）
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return true;
        }

        try {
            // 提取token（去掉"Bearer "前缀）
            String token = authHeader.substring(7);

            // 验证token有效性
            if (!jwtUtil.validateToken(token)) {
                log.warn("Invalid token: {}", token);
                return true;
            }

            // 解析token获取claims
            Claims claims = jwtUtil.parseToken(token);

            // 提取用户信息
            Long userId = jwtUtil.getUserId(token);
            String username = jwtUtil.getUsername(token);
            String phone = (String) claims.get("phone");
            Integer role = ((Number) claims.getOrDefault("role", 0)).intValue();
            Integer gender = ((Number) claims.getOrDefault("gender", 0)).intValue();

            // 将用户信息存储到ThreadLocal
            UserContext.UserInfo userInfo = new UserContext.UserInfo(userId, username, phone, role, gender);
            UserContext.setUser(userInfo);

            log.debug("User authentication successful: userId={}, username={}", userId, username);
            return true;
        } catch (Exception e) {
            log.error("Token validation error: ", e);
            // 验证失败仍然允许通过，由业务逻辑判断是否需要认证
            return true;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 清除ThreadLocal，防止内存泄漏
        UserContext.clear();
    }
}
