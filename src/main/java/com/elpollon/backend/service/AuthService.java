package com.elpollon.backend.service;

import com.elpollon.backend.domain.user.User;
import com.elpollon.backend.domain.user.UserRepository;
import com.elpollon.backend.dto.auth.AuthResponse;
import com.elpollon.backend.dto.auth.LoginRequest;
import com.elpollon.backend.dto.user.UserResponse;
import com.elpollon.backend.exception.ApiException;
import com.elpollon.backend.security.JwtService;
import com.elpollon.backend.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        // Si las credenciales fallan, AuthenticationManager lanza BadCredentialsException.
        // GlobalExceptionHandler la mapea a 401 con ProblemDetail.
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.username(), req.password()));

        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        String token = jwtService.generateToken(principal);

        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado"));

        return new AuthResponse(token, "Bearer", toUserResponse(user));
    }

    @Transactional(readOnly = true)
    public UserResponse me(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado"));
        return toUserResponse(user);
    }

    private UserResponse toUserResponse(User u) {
        return new UserResponse(
                u.getId(), u.getUsername(), u.getEmail(),
                u.getPhone(), u.getRole().getName());
    }
}