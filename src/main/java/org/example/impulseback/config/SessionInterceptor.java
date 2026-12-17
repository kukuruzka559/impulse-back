package org.example.impulseback.config;

import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.http.HttpMethod;

@Component
public class SessionInterceptor implements HandlerInterceptor {
    @Override public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path=(String)request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        if (path == null) path=request.getRequestURI();
        if (path.startsWith("/api/auth/") || path.startsWith("/swagger-ui") || path.startsWith("/v3/api-docs") || HttpMethod.OPTIONS.matches(request.getMethod())) return true;
        if (request.getSession(false)==null || request.getSession(false).getAttribute("userId")==null) { response.sendError(401,"Authentication required"); return false; }
        return true;
    }
}
