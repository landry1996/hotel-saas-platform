package com.toltect.hotelplatform.platform.core.application.service;

import com.toltect.hotelplatform.platform.core.application.dto.PlatformUserProfileDto;
import com.toltect.hotelplatform.platform.core.application.dto.TenantMembershipDto;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.PlatformUserJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.TenantMembershipJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.PlatformUserJpaRepository;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantMembershipJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class PlatformUserQueryService {

    private final PlatformUserJpaRepository repository;
    private final TenantMembershipJpaRepository membershipRepository;

    public PlatformUserQueryService(PlatformUserJpaRepository repository,
                                    TenantMembershipJpaRepository membershipRepository) {
        this.repository = repository;
        this.membershipRepository = membershipRepository;
    }

    public Optional<PlatformUserProfileDto> findById(UUID id) {
        return repository.findById(id).map(this::toDto);
    }

    public Optional<PlatformUserProfileDto> findByEmail(String email) {
        return repository.findByEmailIgnoreCase(email).map(this::toDto);
    }

    public List<TenantMembershipDto> listMemberships(UUID platformUserId) {
        return membershipRepository.findByPlatformUser_Id(platformUserId).stream()
                .map(this::toMembershipDto)
                .toList();
    }

    private TenantMembershipDto toMembershipDto(TenantMembershipJpaEntity m) {
        return new TenantMembershipDto(
                m.getId(),
                m.getPlatformUser().getId(),
                m.getPlatformUser().getFirstName(),
                m.getPlatformUser().getLastName(),
                m.getPlatformUser().getEmail(),
                m.getRoleCode(),
                m.isOwner(),
                m.isDefaultMembership(),
                m.getStatus()
        );
    }

    private PlatformUserProfileDto toDto(PlatformUserJpaEntity e) {
        return new PlatformUserProfileDto(
                e.getId(),
                e.getFirstName(),
                e.getLastName(),
                e.getEmail(),
                e.getPhoneNumber(),
                e.getIdentityDocumentType(),
                e.getIdentityDocumentNumber(),
                e.getNationalityCode(),
                e.getGender(),
                e.getProfessionalActivity(),
                e.getStatus(),
                e.isMfaEnabled(),
                e.getEmailVerifiedAt(),
                e.getPhoneVerifiedAt(),
                e.getLastLoginAt()
        );
    }
}
