package com.esmt.pointage.controller;

import com.esmt.pointage.dto.LoginRequest;
import com.esmt.pointage.dto.LoginResponse;
import com.esmt.pointage.service.AuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/api/auth/login")
    public LoginResponse login(@RequestBody LoginRequest loginRequest) {
    return authService.login(loginRequest.getEmail(), loginRequest.getPassword());
    }

}
