package com.toltect.hotelplatform.platform.core.infrastructure.web;

import com.toltect.hotelplatform.platform.core.application.dto.PlanDto;
import com.toltect.hotelplatform.platform.core.application.dto.TenantSubscriptionDto;
import com.toltect.hotelplatform.platform.core.application.service.SubscriptionApplicationService;
import com.toltect.hotelplatform.platform.core.domain.model.SaasPlan;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/platform")
public class SubscriptionController {

    private final SubscriptionApplicationService subscriptionService;

    public SubscriptionController(SubscriptionApplicationService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @GetMapping("/plans")
    public List<PlanDto> catalog() {
        return PlanDto.catalog();
    }

    @GetMapping("/tenants/{tenantId}/subscription")
    public ResponseEntity<TenantSubscriptionDto> get(@PathVariable UUID tenantId) {
        return subscriptionService.findByTenantId(tenantId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/tenants/{tenantId}/subscription")
    @ResponseStatus(HttpStatus.CREATED)
    public TenantSubscriptionDto createTrial(@PathVariable UUID tenantId,
                                             @RequestParam(defaultValue = "STARTER") SaasPlan plan) {
        return subscriptionService.createTrialSubscription(tenantId, plan);
    }

    @PutMapping("/tenants/{tenantId}/subscription/plan")
    public TenantSubscriptionDto upgrade(@PathVariable UUID tenantId, @RequestParam SaasPlan plan) {
        return subscriptionService.upgradePlan(tenantId, plan);
    }

    @PutMapping("/tenants/{tenantId}/subscription/activate")
    public TenantSubscriptionDto activate(@PathVariable UUID tenantId) {
        return subscriptionService.activate(tenantId);
    }

    @PutMapping("/tenants/{tenantId}/subscription/cancel")
    public TenantSubscriptionDto cancel(@PathVariable UUID tenantId) {
        return subscriptionService.cancel(tenantId);
    }
}
