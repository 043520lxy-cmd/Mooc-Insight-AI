package com.mooc.interceptor;

import com.mooc.common.Result;
import com.mooc.utils.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;

/**
 * JWT Token拦截器
 * 用于验证用户身份和权限
 */
public class JwtInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestMethod = request.getMethod();
        
        // 放行预检请求
        if ("OPTIONS".equals(requestMethod)) {
            return true;
        }
        
        String requestURI = request.getRequestURI();
        
        // 放行登录、注册、错误页面等不需要鉴权的请求
        if (requestURI.contains("/login") || 
            requestURI.contains("/register") || 
            requestURI.contains("/error") || 
            (requestURI.contains("/api/images") && !requestURI.contains("/upload")) ||
            requestURI.contains("/api/proxy")) {
            return true;
        }
        
        // 获取Token
        String token = request.getHeader("Authorization");
        
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7); // 移除"Bearer "前缀
        }
        
        // 验证Token
        Claims claims = JwtUtil.parseToken(token);
        
        if (claims == null) {
            // Token无效，返回401错误
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            
            Result<String> errorResult = Result.error("身份认证失败，请重新登录");
            String jsonResponse = objectMapper.writeValueAsString(errorResult);
            
            PrintWriter writer = response.getWriter();
            writer.write(jsonResponse);
            writer.flush();
            return false;
        }
        
        // 获取用户信息
        Integer userId = claims.get("userId", Integer.class);
        Integer userRole = claims.get("userRole", Integer.class);
        
        // 将用户信息存储到请求属性中，供后续使用
        request.setAttribute("userId", userId);
        request.setAttribute("userRole", userRole);
        
        // 检查管理员权限
        if (requestURI.contains("/admin/")) {
            if (userRole == null || userRole != 0) { // 0表示管理员
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json;charset=UTF-8");
                
                Result<String> errorResult = Result.error("权限不足，仅管理员可访问");
                String jsonResponse = objectMapper.writeValueAsString(errorResult);
                
                PrintWriter writer = response.getWriter();
                writer.write(jsonResponse);
                writer.flush();
                return false;
            }
        }
        
        return true;
    }
}