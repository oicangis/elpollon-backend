package com.elpollon.backend.dto.auth;

import com.elpollon.backend.dto.user.UserResponse;

public record AuthResponse(
        String token,
        String tokenType,
        UserResponse user
) {}