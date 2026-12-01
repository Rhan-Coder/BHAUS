package com.cituccs.bhaus.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

// Every /api request (except /api/auth/**) must carry a valid login token.
@Component
public class AuthInterceptor implements HandlerInterceptor {
    private final JwtUtil jwt;

    public AuthInterceptor(JwtUtil jwt) { this.jwt = jwt; }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        if ("OPTIONS".equals(req.getMethod())) return true; // browser preflight
        try {
            String h = req.getHeader("Authorization");
            if (h == null || !h.startsWith("Bearer ")) throw new JwtException("no token");
            Claims c = jwt.parse(h.substring(7));
            req.setAttribute("userId", Long.valueOf(c.getSubject()));
            req.setAttribute("role", c.get("role", String.class));
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            res.setStatus(401);
            res.setContentType("application/json");
            res.getWriter().write("{\"error\":\"Please log in again\"}");
            return false;
        }
    }
}
