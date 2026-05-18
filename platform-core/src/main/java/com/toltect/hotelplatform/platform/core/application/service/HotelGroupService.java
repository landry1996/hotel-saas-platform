package com.toltect.hotelplatform.platform.core.application.service;

import com.toltect.hotelplatform.platform.core.application.dto.CreateHotelGroupRequest;
import com.toltect.hotelplatform.platform.core.application.dto.HotelGroupDto;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity.HotelGroupJpaEntity;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.HotelGroupJpaRepository;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class HotelGroupService {

    private final HotelGroupJpaRepository repository;

    public HotelGroupService(HotelGroupJpaRepository repository) {
        this.repository = repository;
    }

    public HotelGroupDto register(CreateHotelGroupRequest request) {
        if (repository.existsByCode(request.code())) {
            throw new IllegalArgumentException("Hotel group code already in use: " + request.code());
        }
        HotelGroupJpaEntity entity = new HotelGroupJpaEntity();
        entity.setId(UUID.randomUUID());
        entity.setCode(request.code());
        entity.setName(request.name());
        entity.setHqCountryCode(request.hqCountryCode());
        entity.setStatus("ACTIVE");
        return toDto(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<HotelGroupDto> listAll() {
        return repository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public HotelGroupDto getByCode(String code) {
        return repository.findByCode(code)
                .map(this::toDto)
                .orElseThrow(() -> new NotFoundException("Hotel group not found: " + code));
    }

    private HotelGroupDto toDto(HotelGroupJpaEntity e) {
        return new HotelGroupDto(e.getId(), e.getCode(), e.getName(), e.getHqCountryCode(), e.getStatus());
    }
}
