package com.realestate.controller;

import com.realestate.dto.*;
import com.realestate.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@RequestBody RegisterRequest request) {
        ApiResponse response = authService.register(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@RequestBody LoginRequest request) {
        ApiResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse> getProfile(@RequestAttribute("userId") Long userId) {
        return authService.getUserById(userId)
                .map(user -> {
                    AuthResponse authResponse = new AuthResponse(null, user.getId(), user.getFullName(), user.getEmail(), user.getRole().name());
                    return ResponseEntity.ok(new ApiResponse(true, "Profile retrieved", authResponse));
                })
                .orElse(ResponseEntity.ok(new ApiResponse(false, "User not found")));
    }
}
