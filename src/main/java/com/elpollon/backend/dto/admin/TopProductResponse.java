package com.elpollon.backend.dto.admin;

public record TopProductResponse(
        String productName,
        Long totalSold
) {}