package org.example.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Authentication Controller
 * Handles user login requests and returns a simple response
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    /**
     * Generate login response for user
     * POST /api/auth/login
     * Body: { "username": "testuser", "password": "password123" }
     *
     * Note: In production, validate password against encrypted password in database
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
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Login successful");
        response.put("username", loginRequest.getUsername());

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * Login request DTO
     */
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
