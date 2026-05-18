package com.toltect.hotelplatform.property.application.service;

import com.toltect.hotelplatform.property.application.command.AddOutletCommand;
import com.toltect.hotelplatform.property.application.command.CreateHotelGroupCommand;
import com.toltect.hotelplatform.property.application.command.RegisterPropertyCommand;
import com.toltect.hotelplatform.property.application.dto.*;
import com.toltect.hotelplatform.property.domain.model.*;
import com.toltect.hotelplatform.property.domain.port.in.*;
import com.toltect.hotelplatform.property.domain.port.out.*;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class HotelGroupApplicationService
        implements CreateHotelGroupUseCase, RegisterPropertyUseCase, AddOutletUseCase,
                   GetGroupPortfolioUseCase, ManageLoyaltyPolicyUseCase, ManageInventoryShareUseCase {

    private final LoadHotelGroupPort loadHotelGroupPort;
    private final SaveHotelGroupPort saveHotelGroupPort;
    private final LoadPropertyPort loadPropertyPort;
    private final SavePropertyPort savePropertyPort;
    private final LoadOutletPort loadOutletPort;
    private final SaveOutletPort saveOutletPort;
    private final LoadLoyaltyPolicyPort loadLoyaltyPolicyPort;
    private final SaveLoyaltyPolicyPort saveLoyaltyPolicyPort;
    private final LoadInventorySharePort loadInventorySharePort;
    private final SaveInventorySharePort saveInventorySharePort;
    private final ApplicationEventPublisher eventPublisher;

    public HotelGroupApplicationService(LoadHotelGroupPort loadHotelGroupPort,
                                        SaveHotelGroupPort saveHotelGroupPort,
                                        LoadPropertyPort loadPropertyPort,
                                        SavePropertyPort savePropertyPort,
                                        LoadOutletPort loadOutletPort,
                                        SaveOutletPort saveOutletPort,
                                        LoadLoyaltyPolicyPort loadLoyaltyPolicyPort,
                                        SaveLoyaltyPolicyPort saveLoyaltyPolicyPort,
                                        LoadInventorySharePort loadInventorySharePort,
                                        SaveInventorySharePort saveInventorySharePort,
                                        ApplicationEventPublisher eventPublisher) {
        this.loadHotelGroupPort = loadHotelGroupPort;
        this.saveHotelGroupPort = saveHotelGroupPort;
        this.loadPropertyPort = loadPropertyPort;
        this.savePropertyPort = savePropertyPort;
        this.loadOutletPort = loadOutletPort;
        this.saveOutletPort = saveOutletPort;
        this.loadLoyaltyPolicyPort = loadLoyaltyPolicyPort;
        this.saveLoyaltyPolicyPort = saveLoyaltyPolicyPort;
        this.loadInventorySharePort = loadInventorySharePort;
        this.saveInventorySharePort = saveInventorySharePort;
        this.eventPublisher = eventPublisher;
    }

    // ── CreateHotelGroupUseCase ───────────────────────────────────────────────

    @Override
    public HotelGroupDto create(CreateHotelGroupCommand cmd) {
        if (loadHotelGroupPort.loadByCode(cmd.code()).isPresent()) {
            throw new IllegalArgumentException("HotelGroup code already in use: " + cmd.code());
        }
        HotelGroup group = HotelGroup.create(cmd.code(), cmd.name(), cmd.hqCountryCode());
        return toDto(saveHotelGroupPort.save(group));
    }

    // ── RegisterPropertyUseCase ───────────────────────────────────────────────

    @Override
    public PropertyDto register(RegisterPropertyCommand cmd) {
        Property property = Property.create(cmd.groupId(), cmd.tenantId(), cmd.propertyCode(),
                cmd.name(), cmd.countryCode(), cmd.city(), cmd.starRating(), cmd.timezone());
        if (property.isPartOfGroup()) {
            loadHotelGroupPort.loadById(property.groupId())
                    .orElseThrow(() -> new NotFoundException("HotelGroup not found: " + property.groupId()));
        }
        return toDto(savePropertyPort.save(property));
    }

    // ── AddOutletUseCase ──────────────────────────────────────────────────────

    @Override
    public OutletDto add(AddOutletCommand cmd) {
        loadPropertyPort.loadById(cmd.propertyId())
                .orElseThrow(() -> new NotFoundException("Property not found: " + cmd.propertyId()));
        Outlet outlet = Outlet.create(cmd.propertyId(), cmd.name(), cmd.type(), cmd.capacity());
        return toDto(saveOutletPort.save(outlet));
    }

    // ── GetGroupPortfolioUseCase ──────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<HotelGroupDto> listAllGroups() {
        return loadHotelGroupPort.loadAll().stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<HotelGroupDto> findGroupById(UUID groupId) {
        return loadHotelGroupPort.loadById(groupId).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<HotelGroupDto> findGroupByCode(String code) {
        return loadHotelGroupPort.loadByCode(code).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PropertyDto> findPropertyByTenantId(UUID tenantId) {
        return loadPropertyPort.loadByTenantId(tenantId).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropertyDto> listPropertiesByGroup(UUID groupId) {
        return loadPropertyPort.loadByGroupId(groupId).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public GroupPortfolioDto getPortfolio(UUID groupId) {
        HotelGroup group = loadHotelGroupPort.loadById(groupId)
                .orElseThrow(() -> new NotFoundException("HotelGroup not found: " + groupId));
        List<Property> properties = loadPropertyPort.loadByGroupId(groupId);
        List<OutletDto> outlets = properties.stream()
                .flatMap(p -> loadOutletPort.loadByPropertyId(p.id()).stream())
                .map(this::toDto)
                .toList();
        List<PropertyLoyaltyPolicyDto> policies = loadLoyaltyPolicyPort.loadActiveByGroupId(groupId)
                .stream().map(this::toDto).toList();
        List<PropertyInventoryShareDto> shares = properties.stream()
                .flatMap(p -> loadInventorySharePort.loadActiveBySourcePropertyId(p.id()).stream())
                .map(this::toDto)
                .toList();
        return new GroupPortfolioDto(toDto(group), properties.stream().map(this::toDto).toList(),
                outlets, policies, shares);
    }

    // ── ManageLoyaltyPolicyUseCase ────────────────────────────────────────────

    @Override
    public PropertyLoyaltyPolicyDto createPolicy(UUID groupId, CrossPropertyPolicyType type,
                                                  BigDecimal earnMultiplier, BigDecimal redeemMultiplier,
                                                  OffsetDateTime effectiveFrom, OffsetDateTime effectiveTo) {
        loadHotelGroupPort.loadById(groupId)
                .orElseThrow(() -> new NotFoundException("HotelGroup not found: " + groupId));
        PropertyLoyaltyPolicy policy = new PropertyLoyaltyPolicy(UUID.randomUUID(), groupId, type,
                earnMultiplier, redeemMultiplier, effectiveFrom, effectiveTo, null, null);
        return toDto(saveLoyaltyPolicyPort.save(policy));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropertyLoyaltyPolicyDto> listActivePolicies(UUID groupId) {
        return loadLoyaltyPolicyPort.loadActiveByGroupId(groupId).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropertyLoyaltyPolicyDto> listAllPolicies(UUID groupId) {
        return loadLoyaltyPolicyPort.loadByGroupId(groupId).stream().map(this::toDto).toList();
    }

    // ── ManageInventoryShareUseCase ───────────────────────────────────────────

    @Override
    public PropertyInventoryShareDto createShare(UUID sourcePropertyId, UUID targetPropertyId,
                                                  String roomTypeCode, int allotment,
                                                  InventoryShareType shareType,
                                                  LocalDate effectiveFrom, LocalDate effectiveTo) {
        loadPropertyPort.loadById(sourcePropertyId)
                .orElseThrow(() -> new NotFoundException("Source property not found: " + sourcePropertyId));
        loadPropertyPort.loadById(targetPropertyId)
                .orElseThrow(() -> new NotFoundException("Target property not found: " + targetPropertyId));
        PropertyInventoryShare share = new PropertyInventoryShare(UUID.randomUUID(), sourcePropertyId,
                targetPropertyId, roomTypeCode, allotment, shareType, effectiveFrom, effectiveTo, null, null);
        return toDto(saveInventorySharePort.save(share));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropertyInventoryShareDto> listActiveShares(UUID propertyId) {
        return loadInventorySharePort.loadActiveBySourcePropertyId(propertyId)
                .stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropertyInventoryShareDto> listAllSharesBySource(UUID sourcePropertyId) {
        return loadInventorySharePort.loadBySourcePropertyId(sourcePropertyId)
                .stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropertyInventoryShareDto> listAllSharesByTarget(UUID targetPropertyId) {
        return loadInventorySharePort.loadByTargetPropertyId(targetPropertyId)
                .stream().map(this::toDto).toList();
    }

    // ── Mappers ───────────────────────────────────────────────────────────────

    private HotelGroupDto toDto(HotelGroup g) {
        return new HotelGroupDto(g.id(), g.code(), g.name(), g.hqCountryCode(), g.status(), g.createdAt());
    }

    private PropertyDto toDto(Property p) {
        return new PropertyDto(p.id(), p.groupId(), p.tenantId(), p.propertyCode(),
                p.name(), p.countryCode(), p.city(), p.starRating(), p.timezone(),
                p.status(), p.createdAt());
    }

    private OutletDto toDto(Outlet o) {
        return new OutletDto(o.id(), o.propertyId(), o.name(), o.type(),
                o.capacity(), o.status(), o.createdAt());
    }

    private PropertyLoyaltyPolicyDto toDto(PropertyLoyaltyPolicy p) {
        return new PropertyLoyaltyPolicyDto(p.id(), p.groupId(), p.policyType(),
                p.earnMultiplier(), p.redeemMultiplier(), p.effectiveFrom(),
                p.effectiveTo(), p.isActive());
    }

    private PropertyInventoryShareDto toDto(PropertyInventoryShare s) {
        return new PropertyInventoryShareDto(s.id(), s.sourcePropertyId(), s.targetPropertyId(),
                s.roomTypeCode(), s.allotment(), s.shareType(), s.effectiveFrom(),
                s.effectiveTo(), s.isActive(), s.createdAt());
    }
}
