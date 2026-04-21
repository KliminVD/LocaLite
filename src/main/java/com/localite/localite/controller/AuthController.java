package com.localite.localite.controller;

import com.localite.localite.dto.AuthRequest;
import com.localite.localite.service.AuthResult;
import com.localite.localite.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Value("${telegram.bot-token}")
    private String botToken;

    @PostMapping("/telegram")
    public ResponseEntity<AuthResult> login(@RequestBody AuthRequest request) {
        AuthResult result = authService.authenticate(request.getInitData(), botToken);
        return ResponseEntity.ok(result);
    }
}