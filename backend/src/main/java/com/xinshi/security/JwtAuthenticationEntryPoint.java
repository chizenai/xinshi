package com.xinshi.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xinshi.dto.ApiResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {
        
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        
        String message = "需要登录才能访问此资源";
        if (authException.getMessage() != null) {
            if (authException.getMessage().contains("expired")) {
                message = "登录已过期，请重新登录";
            } else if (authException.getMessage().contains("invalid") || 
                       authException.getMessage().contains("signature")) {
                message = "无效的登录凭证，请重新登录";
            } else if (authException.getMessage().contains("Bad credentials")) {
                message = "用户名或密码错误";
            }
        }
        
        ApiResponse<Void> apiResponse = ApiResponse.unauthorized(message);
        response.getWriter().write(objectMapper.writeValueAsString(apiResponse));
    }
}
