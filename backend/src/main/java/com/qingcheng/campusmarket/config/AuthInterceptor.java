package com.qingcheng.campusmarket.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qingcheng.campusmarket.common.AdminOnly;
import com.qingcheng.campusmarket.common.LoginRequired;
import com.qingcheng.campusmarket.common.LoginUser;
import com.qingcheng.campusmarket.common.Result;
import com.qingcheng.campusmarket.common.UserContext;
import com.qingcheng.campusmarket.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            try {
                LoginUser user = jwtUtil.parseToken(authorization.substring(7));
                UserContext.set(user);
            } catch (Exception ignored) {
                UserContext.clear();
            }
        }

        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        HandlerMethod method = (HandlerMethod) handler;
        boolean loginRequired = method.hasMethodAnnotation(LoginRequired.class)
                || method.getBeanType().isAnnotationPresent(LoginRequired.class);
        boolean adminOnly = method.hasMethodAnnotation(AdminOnly.class)
                || method.getBeanType().isAnnotationPresent(AdminOnly.class);

        if (adminOnly) {
            loginRequired = true;
        }
        if (loginRequired && UserContext.get() == null) {
            write(response, 401, "登录状态已失效，请重新登录");
            return false;
        }
        if (adminOnly && !UserContext.isAdmin()) {
            write(response, 403, "该操作仅限平台管理员");
            return false;
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private void write(HttpServletResponse response, int code, String message) throws Exception {
        response.setStatus(200);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.fail(code, message)));
    }
}
