package org.example.controller;

import org.example.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Authentication Controller
 * Handles JWT token generation and authentication
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtUtil jwtUtil;

    public AuthController(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    /**
     * Generate JWT token for user
     * POST /api/auth/login
     * Body: { "username": "testuser", "password": "password123" }
     *
     * Note: In production, validate password against encrypted password in database
     * For now, this accepts any username and returns a token
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        if (loginRequest.getUsername() == null || loginRequest.getUsername().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Username is required")
            );
        }

        if (loginRequest.getPassword() == null || loginRequest.getPassword().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Password is required")
            );
        }

        // TODO: In production, validate credentials against database
        // For now, accept any non-empty username and password
        String token = jwtUtil.generateToken(loginRequest.getUsername());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("username", loginRequest.getUsername());
        response.put("type", "Bearer");
        response.put("expiresIn", 3600); // 1 hour in seconds

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * Validate JWT token
     * GET /api/auth/validate
     * Headers: Authorization: Bearer <token>
     */
    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().body(
                    Map.of("valid", false, "message", "Invalid or missing Authorization header")
            );
        }

        String token = authHeader.substring(7); // Remove "Bearer " prefix
        boolean isValid = jwtUtil.isTokenValid(token);

        if (isValid) {
            String username = jwtUtil.extractUsername(token);
            return ResponseEntity.ok(
                    Map.of("valid", true, "username", username, "message", "Token is valid")
            );
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("valid", false, "message", "Token is invalid or expired")
            );
        }
    }

    /**
     * Login request DTO
     */
    @lombok.Data
    public static class LoginRequest {
        private String username;
        private String password;

        // Constructors
        public LoginRequest() {}

        public LoginRequest(String username, String password) {
            this.username = username;
            this.password = password;
        }

        // Getters and Setters
        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
