package com.toltect.hotelplatform.property.application.service;

import com.toltect.hotelplatform.property.application.dto.*;
import com.toltect.hotelplatform.property.domain.model.*;
import com.toltect.hotelplatform.property.domain.port.in.GetConsolidatedReportUseCase;
import com.toltect.hotelplatform.property.domain.port.out.*;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ConsolidatedReportingService implements GetConsolidatedReportUseCase {

    private final LoadHotelGroupPort loadHotelGroupPort;
    private final LoadPropertyPort loadPropertyPort;
    private final LoadOutletPort loadOutletPort;
    private final LoadLoyaltyPolicyPort loadLoyaltyPolicyPort;
    private final LoadInventorySharePort loadInventorySharePort;

    public ConsolidatedReportingService(LoadHotelGroupPort loadHotelGroupPort,
                                        LoadPropertyPort loadPropertyPort,
                                        LoadOutletPort loadOutletPort,
                                        LoadLoyaltyPolicyPort loadLoyaltyPolicyPort,
                                        LoadInventorySharePort loadInventorySharePort) {
        this.loadHotelGroupPort = loadHotelGroupPort;
        this.loadPropertyPort = loadPropertyPort;
        this.loadOutletPort = loadOutletPort;
        this.loadLoyaltyPolicyPort = loadLoyaltyPolicyPort;
        this.loadInventorySharePort = loadInventorySharePort;
    }

    @Override
    public GroupConsolidatedReportDto getReport(UUID groupId) {
        HotelGroup group = loadHotelGroupPort.loadById(groupId)
                .orElseThrow(() -> new NotFoundException("HotelGroup not found: " + groupId));

        List<Property> properties = loadPropertyPort.loadByGroupId(groupId);

        List<PropertySummaryDto> summaries = properties.stream().map(p -> {
            List<Outlet> outlets = loadOutletPort.loadByPropertyId(p.id());
            List<OutletDto> outletDtos = outlets.stream()
                    .map(o -> new OutletDto(o.id(), o.propertyId(), o.name(), o.type(),
                            o.capacity(), o.status(), o.createdAt()))
                    .toList();
            return new PropertySummaryDto(p.id(), p.propertyCode(), p.name(), p.countryCode(),
                    p.city(), p.starRating(), p.status(), outlets.size(), outletDtos);
        }).toList();

        long totalOutlets = summaries.stream().mapToLong(PropertySummaryDto::outletCount).sum();
        long activeCount = properties.stream()
                .filter(p -> p.status() == PropertyStatus.ACTIVE).count();

        List<PropertyLoyaltyPolicyDto> policies = loadLoyaltyPolicyPort.loadActiveByGroupId(groupId)
                .stream()
                .map(p -> new PropertyLoyaltyPolicyDto(p.id(), p.groupId(), p.policyType(),
                        p.earnMultiplier(), p.redeemMultiplier(), p.effectiveFrom(),
                        p.effectiveTo(), p.isActive()))
                .toList();

        List<PropertyInventoryShareDto> shares = properties.stream()
                .flatMap(p -> loadInventorySharePort.loadActiveBySourcePropertyId(p.id()).stream())
                .map(s -> new PropertyInventoryShareDto(s.id(), s.sourcePropertyId(), s.targetPropertyId(),
                        s.roomTypeCode(), s.allotment(), s.shareType(), s.effectiveFrom(),
                        s.effectiveTo(), s.isActive(), s.createdAt()))
                .toList();

        return new GroupConsolidatedReportDto(
                group.id(), group.name(),
                properties.size(), (int) activeCount, (int) totalOutlets,
                summaries, policies, shares,
                Instant.now()
        );
    }
}
