package com.elpollon.backend.service;

import com.elpollon.backend.domain.subscription.SubscriptionRepository;
import com.elpollon.backend.domain.subscriptionplan.SubscriptionPlan;
import com.elpollon.backend.domain.subscriptionplan.SubscriptionPlanRepository;
import com.elpollon.backend.dto.plan.PlanRequest;
import com.elpollon.backend.exception.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PlanService {

    private final SubscriptionPlanRepository planRepository;
    private final SubscriptionRepository subscriptionRepository;

    public PlanService(SubscriptionPlanRepository planRepository,
                       SubscriptionRepository subscriptionRepository) {
        this.planRepository = planRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    @Transactional(readOnly = true)
    public List<SubscriptionPlan> findActive() {
        // Corrige bug #8: findByIsActiveTrue() en lugar del loop con break del original.
        return planRepository.findByIsActiveTrue();
    }

    @Transactional(readOnly = true)
    public List<SubscriptionPlan> findAll() {
        return planRepository.findAll();
    }

    @Transactional(readOnly = true)
    public SubscriptionPlan findById(Long id) {
        return planRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Plan no encontrado"));
    }

    @Transactional
    public SubscriptionPlan create(PlanRequest req) {
        // El original forzaba EsActiva = true al crear. Replico ese comportamiento:
        // si no se especifica, el plan nace activo (visible).
        boolean active = req.active() != null ? req.active() : true;

        SubscriptionPlan plan = new SubscriptionPlan(
                req.name(),
                req.durationDays(),
                req.description(),
                active,
                req.price()
        );
        return planRepository.save(plan);
    }

    @Transactional
    public SubscriptionPlan update(Long id, PlanRequest req) {
        SubscriptionPlan plan = findById(id);
        // Corrige la restricción del original: se permite editar planes activos.
        // "Retirar" un plan es desactivarlo, no bloquear la edición.
        plan.setName(req.name());
        plan.setDurationDays(req.durationDays());
        plan.setDescription(req.description());
        plan.setPrice(req.price());
        if (req.active() != null) {
            plan.setIsActive(req.active());
        }
        return plan; // dirty checking
    }

    @Transactional
    public void delete(Long id) {
        SubscriptionPlan plan = findById(id);
        if (subscriptionRepository.existsByPlanId(id)) {
            throw ApiException.conflict(
                    "No se puede eliminar el plan: existen suscripciones asociadas. " +
                    "Desactívalo en su lugar con PUT /api/plans/" + id + "/toggle-active");
        }
        planRepository.delete(plan);
    }

    @Transactional
    public SubscriptionPlan toggleActive(Long id) {
        // Corrige bug #9: el id se bindea desde la ruta, no hay parámetro basura.
        SubscriptionPlan plan = findById(id);
        plan.setIsActive(!plan.getIsActive());
        return plan;
    }
}