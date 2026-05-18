package com.toltect.hotelplatform.platform.core.infrastructure.web;

import com.toltect.hotelplatform.platform.core.application.dto.UsageSummaryDto;
import com.toltect.hotelplatform.platform.core.application.service.UsageMeteringService;
import com.toltect.hotelplatform.platform.core.domain.model.MeterKey;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/platform/tenants/{tenantId}/usage")
public class UsageMeteringController {

    private final UsageMeteringService usageMeteringService;

    public UsageMeteringController(UsageMeteringService usageMeteringService) {
        this.usageMeteringService = usageMeteringService;
    }

    @GetMapping
    public List<UsageSummaryDto> all(@PathVariable UUID tenantId) {
        return usageMeteringService.getAllSummaries(tenantId);
    }

    @GetMapping("/{meterKey}")
    public UsageSummaryDto byMeter(@PathVariable UUID tenantId, @PathVariable MeterKey meterKey) {
        return usageMeteringService.getSummary(tenantId, meterKey);
    }

    @GetMapping("/{meterKey}/within-limit")
    public boolean withinLimit(@PathVariable UUID tenantId, @PathVariable MeterKey meterKey) {
        return usageMeteringService.isWithinLimit(tenantId, meterKey);
    }

    @GetMapping("/{meterKey}/history")
    public List<UsageSummaryDto> history(@PathVariable UUID tenantId, @PathVariable MeterKey meterKey) {
        return usageMeteringService.getHistory(tenantId, meterKey);
    }

    @PostMapping("/record")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void record(@PathVariable UUID tenantId,
                       @RequestParam MeterKey meterKey,
                       @RequestParam(defaultValue = "1") long quantity) {
        usageMeteringService.record(tenantId, meterKey, quantity);
    }
}
