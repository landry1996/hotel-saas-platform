package com.toltect.hotelplatform.property.infrastructure.web;

import com.toltect.hotelplatform.property.application.dto.GroupConsolidatedReportDto;
import com.toltect.hotelplatform.property.application.dto.PropertyLoyaltyPolicyDto;
import com.toltect.hotelplatform.property.application.dto.PropertyInventoryShareDto;
import com.toltect.hotelplatform.property.domain.model.CrossPropertyPolicyType;
import com.toltect.hotelplatform.property.domain.model.InventoryShareType;
import com.toltect.hotelplatform.property.domain.port.in.GetConsolidatedReportUseCase;
import com.toltect.hotelplatform.property.domain.port.in.GetGroupPortfolioUseCase;
import com.toltect.hotelplatform.property.domain.port.in.ManageLoyaltyPolicyUseCase;
import com.toltect.hotelplatform.property.domain.port.in.ManageInventoryShareUseCase;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/hotel-groups/{groupId}")
public class ConsolidatedReportController {

    private final GetConsolidatedReportUseCase reportUseCase;
    private final GetGroupPortfolioUseCase portfolioUseCase;
    private final ManageLoyaltyPolicyUseCase loyaltyPolicyUseCase;
    private final ManageInventoryShareUseCase inventoryShareUseCase;

    public ConsolidatedReportController(GetConsolidatedReportUseCase reportUseCase,
                                        GetGroupPortfolioUseCase portfolioUseCase,
                                        ManageLoyaltyPolicyUseCase loyaltyPolicyUseCase,
                                        ManageInventoryShareUseCase inventoryShareUseCase) {
        this.reportUseCase = reportUseCase;
        this.portfolioUseCase = portfolioUseCase;
        this.loyaltyPolicyUseCase = loyaltyPolicyUseCase;
        this.inventoryShareUseCase = inventoryShareUseCase;
    }

    @GetMapping("/consolidated-report")
    public GroupConsolidatedReportDto getReport(@PathVariable UUID groupId) {
        return reportUseCase.getReport(groupId);
    }

    @PostMapping("/loyalty-policies")
    public PropertyLoyaltyPolicyDto createLoyaltyPolicy(
            @PathVariable UUID groupId,
            @RequestBody LoyaltyPolicyRequest req) {
        return loyaltyPolicyUseCase.createPolicy(groupId, req.policyType(),
                req.earnMultiplier(), req.redeemMultiplier(),
                req.effectiveFrom(), req.effectiveTo());
    }

    @GetMapping("/loyalty-policies")
    public List<PropertyLoyaltyPolicyDto> listActivePolicies(@PathVariable UUID groupId) {
        return loyaltyPolicyUseCase.listActivePolicies(groupId);
    }

    @GetMapping("/loyalty-policies/history")
    public List<PropertyLoyaltyPolicyDto> listAllPolicies(@PathVariable UUID groupId) {
        return loyaltyPolicyUseCase.listAllPolicies(groupId);
    }

    @PostMapping("/inventory-shares")
    public PropertyInventoryShareDto createInventoryShare(
            @PathVariable UUID groupId,
            @RequestBody InventoryShareRequest req) {
        return inventoryShareUseCase.createShare(req.sourcePropertyId(), req.targetPropertyId(),
                req.roomTypeCode(), req.allotment(), req.shareType(),
                req.effectiveFrom(), req.effectiveTo());
    }

    @GetMapping("/properties/{propertyId}/inventory-shares")
    public List<PropertyInventoryShareDto> listActiveShares(@PathVariable UUID groupId,
                                                            @PathVariable UUID propertyId) {
        requirePropertyInGroup(groupId, propertyId);
        return inventoryShareUseCase.listActiveShares(propertyId);
    }

    @GetMapping("/properties/{propertyId}/inventory-shares/outgoing")
    public List<PropertyInventoryShareDto> listAllSharesBySource(@PathVariable UUID groupId,
                                                                 @PathVariable UUID propertyId) {
        requirePropertyInGroup(groupId, propertyId);
        return inventoryShareUseCase.listAllSharesBySource(propertyId);
    }

    @GetMapping("/properties/{propertyId}/inventory-shares/incoming")
    public List<PropertyInventoryShareDto> listAllSharesByTarget(@PathVariable UUID groupId,
                                                                 @PathVariable UUID propertyId) {
        requirePropertyInGroup(groupId, propertyId);
        return inventoryShareUseCase.listAllSharesByTarget(propertyId);
    }

    private void requirePropertyInGroup(UUID groupId, UUID propertyId) {
        boolean belongs = portfolioUseCase.listPropertiesByGroup(groupId)
                .stream().anyMatch(p -> propertyId.equals(p.id()));
        if (!belongs) {
            throw new NotFoundException(
                    "Property " + propertyId + " not found in group " + groupId);
        }
    }

    record LoyaltyPolicyRequest(
            @NotNull CrossPropertyPolicyType policyType,
            @NotNull BigDecimal earnMultiplier,
            @NotNull BigDecimal redeemMultiplier,
            @NotNull OffsetDateTime effectiveFrom,
            OffsetDateTime effectiveTo
    ) {}

    record InventoryShareRequest(
            @NotNull UUID sourcePropertyId,
            @NotNull UUID targetPropertyId,
            @NotBlank String roomTypeCode,
            int allotment,
            @NotNull InventoryShareType shareType,
            @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate effectiveFrom,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate effectiveTo
    ) {}
}
