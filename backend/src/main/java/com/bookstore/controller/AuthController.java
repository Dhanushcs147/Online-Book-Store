package com.bookstore.controller;

import com.bookstore.service.AuthService;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** POST /api/auth/signup */
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest req) {
        try {
            if (req.name == null || req.name.isBlank())
                return ResponseEntity.badRequest().body(Map.of("error", "Name is required"));
            if (req.email == null || req.email.isBlank())
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            if (req.password == null || req.password.length() < 6)
                return ResponseEntity.badRequest().body(Map.of("error", "Password must be at least 6 characters"));

            Map<String, Object> result = authService.signup(req.name.trim(), req.email.trim(), req.password);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /** POST /api/auth/login */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        try {
            if (req.email == null || req.email.isBlank())
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            if (req.password == null || req.password.isBlank())
                return ResponseEntity.badRequest().body(Map.of("error", "Password is required"));

            Map<String, Object> result = authService.login(req.email.trim(), req.password);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        }
    }

    // ── Inner request classes ─────────────────────────────────────
    static class SignupRequest {
        public String name;
        public String email;
        public String password;
    }

    static class LoginRequest {
        public String email;
        public String password;
    }
}
