package com.elpollon.backend.controller;

import com.elpollon.backend.dto.auth.AuthResponse;
import com.elpollon.backend.dto.auth.LoginRequest;
import com.elpollon.backend.dto.auth.RegisterRequest;
import com.elpollon.backend.dto.user.UserResponse;
import com.elpollon.backend.security.UserPrincipal;
import com.elpollon.backend.service.AuthService;
import com.elpollon.backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    public AuthController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest req) {
        var user = userService.register(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new UserResponse(user.getId(), user.getUsername(), user.getEmail(),
                        user.getPhone(), user.getRole().getName()));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal UserPrincipal principal) {
        return authService.me(principal.getId());
    }
}