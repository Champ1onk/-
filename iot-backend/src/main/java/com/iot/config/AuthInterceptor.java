package com.iot.config;

import com.iot.common.RequireRole;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Configuration
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod method = (HandlerMethod) handler;
        RequireRole classAnnotation = method.getBeanType().getAnnotation(RequireRole.class);
        RequireRole methodAnnotation = method.getMethodAnnotation(RequireRole.class);

        String requiredRole = null;
        if (methodAnnotation != null) {
            requiredRole = methodAnnotation.value();
        } else if (classAnnotation != null) {
            requiredRole = classAnnotation.value();
        }

        if (requiredRole == null) {
            return true;
        }

        String userId = request.getHeader("X-User-Id");
        String userRole = request.getHeader("X-User-Role");

        if (userId == null) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未登录\",\"data\":null}");
            return false;
        }

        if ("admin".equals(requiredRole) && !"admin".equals(userRole)) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":403,\"message\":\"权限不足\",\"data\":null}");
            return false;
        }

        return true;
    }
}
