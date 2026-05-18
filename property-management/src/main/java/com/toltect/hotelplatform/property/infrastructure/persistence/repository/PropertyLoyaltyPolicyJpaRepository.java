package com.toltect.hotelplatform.property.infrastructure.persistence.repository;

import com.toltect.hotelplatform.property.infrastructure.persistence.entity.PropertyLoyaltyPolicyJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface PropertyLoyaltyPolicyJpaRepository
        extends JpaRepository<PropertyLoyaltyPolicyJpaEntity, UUID> {

    List<PropertyLoyaltyPolicyJpaEntity> findByGroupId(UUID groupId);

    @Query("SELECT p FROM PropertyLoyaltyPolicyJpaEntity p " +
           "WHERE p.groupId = :groupId " +
           "AND p.effectiveFrom <= :now " +
           "AND (p.effectiveTo IS NULL OR p.effectiveTo > :now)")
    List<PropertyLoyaltyPolicyJpaEntity> findActiveByGroupId(
            @Param("groupId") UUID groupId, @Param("now") OffsetDateTime now);
}
