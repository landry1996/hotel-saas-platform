package com.toltect.hotelplatform.property.infrastructure.persistence.adapter;

import com.toltect.hotelplatform.property.domain.model.*;
import com.toltect.hotelplatform.property.domain.port.out.*;
import com.toltect.hotelplatform.property.infrastructure.persistence.entity.PropertyInventoryShareJpaEntity;
import com.toltect.hotelplatform.property.infrastructure.persistence.entity.PropertyLoyaltyPolicyJpaEntity;
import com.toltect.hotelplatform.property.infrastructure.persistence.repository.PropertyInventoryShareJpaRepository;
import com.toltect.hotelplatform.property.infrastructure.persistence.repository.PropertyLoyaltyPolicyJpaRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Component
public class PolicyJpaAdapter
        implements LoadLoyaltyPolicyPort, SaveLoyaltyPolicyPort,
                   LoadInventorySharePort, SaveInventorySharePort {

    private final PropertyLoyaltyPolicyJpaRepository loyaltyPolicyRepo;
    private final PropertyInventoryShareJpaRepository inventoryShareRepo;

    public PolicyJpaAdapter(PropertyLoyaltyPolicyJpaRepository loyaltyPolicyRepo,
                            PropertyInventoryShareJpaRepository inventoryShareRepo) {
        this.loyaltyPolicyRepo = loyaltyPolicyRepo;
        this.inventoryShareRepo = inventoryShareRepo;
    }

    // ── Loyalty policy ────────────────────────────────────────────────────────

    @Override
    public List<PropertyLoyaltyPolicy> loadByGroupId(UUID groupId) {
        return loyaltyPolicyRepo.findByGroupId(groupId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<PropertyLoyaltyPolicy> loadActiveByGroupId(UUID groupId) {
        return loyaltyPolicyRepo.findActiveByGroupId(groupId, OffsetDateTime.now())
                .stream().map(this::toDomain).toList();
    }

    @Override
    public PropertyLoyaltyPolicy save(PropertyLoyaltyPolicy policy) {
        return toDomain(loyaltyPolicyRepo.save(toEntity(policy)));
    }

    // ── Inventory share ───────────────────────────────────────────────────────

    @Override
    public List<PropertyInventoryShare> loadBySourcePropertyId(UUID sourcePropertyId) {
        return inventoryShareRepo.findBySourcePropertyId(sourcePropertyId)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public List<PropertyInventoryShare> loadByTargetPropertyId(UUID targetPropertyId) {
        return inventoryShareRepo.findByTargetPropertyId(targetPropertyId)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public List<PropertyInventoryShare> loadActiveBySourcePropertyId(UUID sourcePropertyId) {
        return inventoryShareRepo.findActiveBySourcePropertyId(sourcePropertyId, LocalDate.now())
                .stream().map(this::toDomain).toList();
    }

    @Override
    public PropertyInventoryShare save(PropertyInventoryShare share) {
        return toDomain(inventoryShareRepo.save(toEntity(share)));
    }

    // ── Mappers ───────────────────────────────────────────────────────────────

    private PropertyLoyaltyPolicy toDomain(PropertyLoyaltyPolicyJpaEntity e) {
        return new PropertyLoyaltyPolicy(e.getId(), e.getGroupId(),
                CrossPropertyPolicyType.valueOf(e.getPolicyType()),
                e.getEarnMultiplier(), e.getRedeemMultiplier(),
                e.getEffectiveFrom(), e.getEffectiveTo(),
                e.getCreatedAt(), e.getUpdatedAt());
    }

    private PropertyLoyaltyPolicyJpaEntity toEntity(PropertyLoyaltyPolicy p) {
        PropertyLoyaltyPolicyJpaEntity e = new PropertyLoyaltyPolicyJpaEntity();
        e.setId(p.id());
        e.setGroupId(p.groupId());
        e.setPolicyType(p.policyType().name());
        e.setEarnMultiplier(p.earnMultiplier());
        e.setRedeemMultiplier(p.redeemMultiplier());
        e.setEffectiveFrom(p.effectiveFrom());
        e.setEffectiveTo(p.effectiveTo());
        return e;
    }

    private PropertyInventoryShare toDomain(PropertyInventoryShareJpaEntity e) {
        return new PropertyInventoryShare(e.getId(), e.getSourcePropertyId(), e.getTargetPropertyId(),
                e.getRoomTypeCode(), e.getAllotment(), InventoryShareType.valueOf(e.getShareType()),
                e.getEffectiveFrom(), e.getEffectiveTo(), e.getCreatedAt(), e.getUpdatedAt());
    }

    private PropertyInventoryShareJpaEntity toEntity(PropertyInventoryShare s) {
        PropertyInventoryShareJpaEntity e = new PropertyInventoryShareJpaEntity();
        e.setId(s.id());
        e.setSourcePropertyId(s.sourcePropertyId());
        e.setTargetPropertyId(s.targetPropertyId());
        e.setRoomTypeCode(s.roomTypeCode());
        e.setAllotment(s.allotment());
        e.setShareType(s.shareType().name());
        e.setEffectiveFrom(s.effectiveFrom());
        e.setEffectiveTo(s.effectiveTo());
        return e;
    }
}
