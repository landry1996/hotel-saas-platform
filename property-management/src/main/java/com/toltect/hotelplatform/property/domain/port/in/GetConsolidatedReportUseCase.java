package com.toltect.hotelplatform.property.domain.port.in;

import com.toltect.hotelplatform.property.application.dto.GroupConsolidatedReportDto;

import java.util.UUID;

public interface GetConsolidatedReportUseCase {
    GroupConsolidatedReportDto getReport(UUID groupId);
}
