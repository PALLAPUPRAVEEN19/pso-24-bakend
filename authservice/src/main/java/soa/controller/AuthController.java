package soa.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import soa.dto.ApiResponse;
import soa.dto.AuthResponseDTO;
import soa.entity.Users;
import soa.service.AuthService;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<String>> register(@RequestBody Users user) {

        String msg = service.register(user);

        if ("User already exists".equalsIgnoreCase(msg)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(msg));
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", msg));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponseDTO>> login(@RequestBody Map<String, String> req) {
        String email = req.get("email") != null ? req.get("email") : req.get("userEmail");
        String password = req.get("password");

        AuthResponseDTO authResponse = service.login(email, password);

        if (authResponse == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Invalid Credentials"));
        }

        return ResponseEntity.ok(ApiResponse.success("Login successful", authResponse));
    }

    @GetMapping("/test")
    public ResponseEntity<ApiResponse<String>> test(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("JWT test successful", "JWT Working for: " + auth.getName()));
    }
}