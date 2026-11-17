package com.elpollon.backend.controller;

import com.elpollon.backend.dto.subscription.SubscriptionRequest;
import com.elpollon.backend.dto.subscription.SubscriptionResponse;
import com.elpollon.backend.exception.ApiException;
import com.elpollon.backend.security.UserPrincipal;
import com.elpollon.backend.service.SubscriptionService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @PostMapping
    public SubscriptionResponse subscribe(@AuthenticationPrincipal UserPrincipal user,
                                          @Valid @RequestBody SubscriptionRequest req) {
        return subscriptionService.subscribe(user.getId(), req.planId());
    }

    @GetMapping
    public List<SubscriptionResponse> getByUser(@AuthenticationPrincipal UserPrincipal user) {
        return subscriptionService.findByUser(user.getId());
    }

    @GetMapping("/active")
    public SubscriptionResponse getActive(@AuthenticationPrincipal UserPrincipal user) {
        return subscriptionService.findActive(user.getId())
                .orElseThrow(() -> ApiException.notFound("No tienes una suscripción activa"));
    }
}