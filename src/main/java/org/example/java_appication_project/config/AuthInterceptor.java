package org.example.java_appication_project.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.example.java_appication_project.model.Role;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        HttpSession session = request.getSession(false);

        if (uri.startsWith("/css") || uri.startsWith("/js") || uri.startsWith("/images")
                || uri.equals("/") || uri.startsWith("/auth")) {
            return true;
        }
        if (session == null || session.getAttribute("role") == null) {
            response.sendRedirect("/auth/login");
            return false;
        }

        Role role = (Role) session.getAttribute("role");
        if (uri.startsWith("/student") && role != Role.STUDENT) {
            response.sendRedirect("/403");
            return false;
        }
        if (uri.startsWith("/lecturer") && role != Role.LECTURER) {
            response.sendRedirect("/403");
            return false;
        }
        if (uri.startsWith("/admin") && role != Role.ADMIN) {
            response.sendRedirect("/403");
            return false;
        }
        return true;
    }
}
