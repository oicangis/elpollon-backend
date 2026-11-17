package com.elpollon.backend.dto.user;

public record UserResponse(Long id, String username, String email, String phone, String role) {}