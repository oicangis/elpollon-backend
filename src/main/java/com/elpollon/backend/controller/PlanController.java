package com.elpollon.backend.controller;

import com.elpollon.backend.domain.subscriptionplan.SubscriptionPlan;
import com.elpollon.backend.dto.plan.PlanRequest;
import com.elpollon.backend.dto.plan.PlanResponse;
import com.elpollon.backend.service.PlanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/plans")
public class PlanController {

    private final PlanService planService;

    public PlanController(PlanService planService) {
        this.planService = planService;
    }

    @GetMapping
    public List<PlanResponse> getActive() {
        return planService.findActive().stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public PlanResponse getById(@PathVariable Long id) {
        return toResponse(planService.findById(id));
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public List<PlanResponse> getAll() {
        return planService.findAll().stream().map(this::toResponse).toList();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PlanResponse> create(@Valid @RequestBody PlanRequest req) {
        SubscriptionPlan plan = planService.create(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(plan));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public PlanResponse update(@PathVariable Long id, @Valid @RequestBody PlanRequest req) {
        return toResponse(planService.update(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        planService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/toggle-active")
    @PreAuthorize("hasRole('ADMIN')")
    public PlanResponse toggleActive(@PathVariable Long id) {
        return toResponse(planService.toggleActive(id));
    }

    private PlanResponse toResponse(SubscriptionPlan p) {
        return new PlanResponse(p.getId(), p.getName(), p.getDurationDays(),
                p.getDescription(), p.getIsActive(), p.getPrice());
    }
}