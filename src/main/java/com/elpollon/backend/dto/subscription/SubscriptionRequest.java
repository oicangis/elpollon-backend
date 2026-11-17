package com.elpollon.backend.dto.subscription;

import jakarta.validation.constraints.NotNull;

public record SubscriptionRequest(
        @NotNull Long planId
) {}