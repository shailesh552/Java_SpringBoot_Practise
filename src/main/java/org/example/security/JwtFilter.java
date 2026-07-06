package org.example.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT Filter to validate token on every request
 * Intercepts all incoming requests and validates JWT token from Authorization header
 */
@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Skip JWT validation for public endpoints
        String requestPath = request.getRequestURI();
        if (requestPath.startsWith("/api/auth/") || requestPath.startsWith("/api/public/")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // Extract token from Authorization header
            String token = extractTokenFromRequest(request);

            if (token != null && jwtUtil.isTokenValid(token)) {
                // Token is valid, proceed with the request
                String username = jwtUtil.extractUsername(token);
                request.setAttribute("username", username);
                filterChain.doFilter(request, response);
            } else {
                // Invalid or missing token
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"error\": \"Unauthorized - Invalid or missing JWT token\"}");
                response.setContentType("application/json");
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"Unauthorized - " + e.getMessage() + "\"}");
            response.setContentType("application/json");
        }
    }

    /**
     * Extract JWT token from Authorization header
     * Expected format: Bearer <token>
     */
    private String extractTokenFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7); // Remove "Bearer " prefix
        }
        return null;
    }
}
