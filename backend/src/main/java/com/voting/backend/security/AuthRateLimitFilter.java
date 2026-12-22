package com.voting.backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.dao.DataAccessException;
import org.springframework.web.filter.OncePerRequestFilter;

public class AuthRateLimitFilter extends OncePerRequestFilter {

    private final RateLimitService rateLimitService;

    public AuthRateLimitFilter(RateLimitService service) {
        this.rateLimitService = service;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws ServletException, IOException {

        String path = request.getServletPath();

        boolean login = path.equals("/api/v1/auth/login");
        boolean register = path.equals("/api/v1/auth/register");

        if (!"POST".equals(request.getMethod())
                || (!login && !register)) {
            chain.doFilter(request, response);
            return;
        }

        String ip = request.getRemoteAddr();
        int limit = login ? 5 : 3;
        long window = 60;

        boolean allowed;

        try {
            allowed = rateLimitService.allow(
                (login ? "login:" : "register:") + ip,
                limit,
                window
            );
        } catch (DataAccessException ex) {
            response.setStatus(503);
            response.setContentType("application/json");
            response.getWriter().write(
                "{\"message\":\"Service temporarily unavailable\"}"
            );
            return;
        }

        if (!allowed) {
            response.setStatus(429);
            response.setHeader("Retry-After", "60");
            response.setContentType("application/json");
            response.getWriter().write(
                "{\"message\":\"Too many requests\"}"
            );
            return;
        }

        chain.doFilter(request, response);
    }
}
