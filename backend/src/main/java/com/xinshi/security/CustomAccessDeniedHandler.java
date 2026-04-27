package com.xinshi.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xinshi.dto.ApiResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException, ServletException {
        
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        
        String message = "没有权限执行此操作，请先登录";
        if (accessDeniedException.getMessage() != null) {
            message = accessDeniedException.getMessage();
        }
        
        ApiResponse<Void> apiResponse = ApiResponse.forbidden(message);
        response.getWriter().write(objectMapper.writeValueAsString(apiResponse));
    }
}
