package com.toltect.hotelplatform.property.domain.port.in;

import com.toltect.hotelplatform.property.application.dto.GroupPortfolioDto;
import com.toltect.hotelplatform.property.application.dto.HotelGroupDto;
import com.toltect.hotelplatform.property.application.dto.PropertyDto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GetGroupPortfolioUseCase {
    List<HotelGroupDto> listAllGroups();
    Optional<HotelGroupDto> findGroupById(UUID groupId);
    Optional<HotelGroupDto> findGroupByCode(String code);
    GroupPortfolioDto getPortfolio(UUID groupId);
    Optional<PropertyDto> findPropertyByTenantId(UUID tenantId);
    List<PropertyDto> listPropertiesByGroup(UUID groupId);
}
