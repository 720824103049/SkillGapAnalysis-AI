
package com.skillgap.skill_ai.Controller;

import com.skillgap.skill_ai.Service.AuthService;
import com.skillgap.skill_ai.dto.LoginRequest;
import com.skillgap.skill_ai.dto.AuthResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Login API
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }
    @PostMapping("/reset-password")
public ResponseEntity<String> resetPassword(
        @RequestParam String email,
        @RequestParam String newPassword) {

    authService.resetPassword(email, newPassword);

    return ResponseEntity.ok("Password updated successfully");
}
}
