package com.elpollon.backend.service;

import com.elpollon.backend.domain.subscription.Subscription;
import com.elpollon.backend.domain.subscription.SubscriptionRepository;
import com.elpollon.backend.domain.subscriptionplan.SubscriptionPlan;
import com.elpollon.backend.domain.subscriptionplan.SubscriptionPlanRepository;
import com.elpollon.backend.domain.user.User;
import com.elpollon.backend.domain.user.UserRepository;
import com.elpollon.backend.dto.subscription.SubscriptionResponse;
import com.elpollon.backend.exception.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionPlanRepository planRepository;
    private final UserRepository userRepository;

    public SubscriptionService(SubscriptionRepository subscriptionRepository,
                               SubscriptionPlanRepository planRepository,
                               UserRepository userRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.planRepository = planRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public SubscriptionResponse subscribe(Long userId, Long planId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado"));

        SubscriptionPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> ApiException.notFound("Plan no encontrado"));

        // Decisión 1: solo planes activos son adquiribles
        if (!plan.getIsActive()) {
            throw ApiException.badRequest("El plan no está disponible para adquisición");
        }

        // Decisión 2: solo una suscripción activa a la vez
        findActiveSubscription(userId).ifPresent(active -> {
            throw ApiException.conflict(
                    "Ya tienes una suscripción activa hasta " + active.getEndDate());
        });

        LocalDate start = LocalDate.now();
        // Corrige bug #12: duration_days como INTEGER, sumado directamente.
        // Antes: plan.Duracion.Value.Hour (extraía horas de un TIME, roto para > 24h).
        LocalDate end = start.plusDays(plan.getDurationDays());

        Subscription sub = subscriptionRepository.save(
                new Subscription(user, plan, start, end));

        return toResponse(sub);
    }

    @Transactional(readOnly = true)
    public List<SubscriptionResponse> findByUser(Long userId) {
        return subscriptionRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<SubscriptionResponse> findActive(Long userId) {
        return findActiveSubscription(userId).map(this::toResponse);
    }

    private Optional<Subscription> findActiveSubscription(Long userId) {
        LocalDate today = LocalDate.now();
        return subscriptionRepository.findByUserId(userId).stream()
                .filter(s -> !s.getEndDate().isBefore(today))
                .findFirst();
    }

    private SubscriptionResponse toResponse(Subscription s) {
        LocalDate today = LocalDate.now();
        boolean active = !s.getEndDate().isBefore(today);
        return new SubscriptionResponse(
                s.getId(),
                s.getPlan().getId(),
                s.getPlan().getName(),
                s.getPlan().getDescription(),
                s.getStartDate(),
                s.getEndDate(),
                s.getPlan().getPrice(),
                active
        );
    }
}