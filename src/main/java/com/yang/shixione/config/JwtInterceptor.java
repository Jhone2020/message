package com.yang.shixione.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yang.shixione.common.Result.ReturnResult;
import com.yang.shixione.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.PrintWriter;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 前置拦截：请求处理前校验Token
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 排除登录接口（登录接口不需要Token）
        String requestURI = request.getRequestURI();
        if (requestURI.contains("/user/login")) {
            return true; // 放行登录接口
        }

        // 2. 获取请求头里的Token（格式：Bearer token）
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            // Token为空或格式错误，返回401
            returnJson(response, ReturnResult.fail(401, "请先登录（Token为空）"));
            return false;
        }

        // 3. 提取纯Token（去掉Bearer前缀）
        token = token.substring(7);

        try {
            // 4. 校验Token是否过期
            if (jwtUtil.isTokenExpired(token)) {
                returnJson(response, ReturnResult.fail(401, "Token已过期，请重新登录"));
                return false;
            }

            // 5. 解析Token获取用户ID，存入请求属性（后续接口可直接获取）
            Long userId = jwtUtil.getUserIdFromToken(token);
            request.setAttribute("userId", userId);

            // 6. Token校验通过，放行
            return true;
        } catch (Exception e) {
            // Token解析失败（伪造/错误）
            returnJson(response, ReturnResult.fail(401, "Token无效：" + e.getMessage()));
            return false;
        }
    }

    /**
     * 统一返回JSON格式的错误信息
     */
    private void returnJson(HttpServletResponse response, ReturnResult<?> result) throws Exception {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=utf-8");
        PrintWriter writer = response.getWriter();
        writer.write(new ObjectMapper().writeValueAsString(result));
        writer.close();
        response.flushBuffer();
    }

}
