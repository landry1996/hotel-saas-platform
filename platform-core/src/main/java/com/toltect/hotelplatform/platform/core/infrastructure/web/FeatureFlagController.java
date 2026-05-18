package com.toltect.hotelplatform.platform.core.infrastructure.web;

import com.toltect.hotelplatform.platform.core.application.dto.FeatureFlagDto;
import com.toltect.hotelplatform.platform.core.application.service.FeatureAccessService;
import com.toltect.hotelplatform.platform.core.domain.model.PlanFeature;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/platform/tenants/{tenantId}/feature-flags")
public class FeatureFlagController {

    private final FeatureAccessService featureAccessService;

    public FeatureFlagController(FeatureAccessService featureAccessService) {
        this.featureAccessService = featureAccessService;
    }

    @GetMapping
    public List<FeatureFlagDto> list(@PathVariable UUID tenantId) {
        return featureAccessService.listOverrides(tenantId);
    }

    @GetMapping("/{feature}/check")
    public boolean check(@PathVariable UUID tenantId, @PathVariable PlanFeature feature) {
        return featureAccessService.isEnabled(tenantId, feature);
    }

    @PutMapping("/{feature}")
    public FeatureFlagDto setOverride(@PathVariable UUID tenantId,
                                      @PathVariable PlanFeature feature,
                                      @RequestParam boolean enabled,
                                      @RequestParam(required = false) String reason) {
        return featureAccessService.setOverride(tenantId, feature, enabled, reason);
    }

    @DeleteMapping("/{feature}")
    public void removeOverride(@PathVariable UUID tenantId, @PathVariable PlanFeature feature) {
        featureAccessService.removeOverride(tenantId, feature);
    }
}
