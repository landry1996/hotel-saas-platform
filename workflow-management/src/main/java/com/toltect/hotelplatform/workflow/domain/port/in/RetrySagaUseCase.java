package com.toltect.hotelplatform.workflow.domain.port.in;

import com.toltect.hotelplatform.workflow.application.dto.SagaInstanceDto;

import java.util.UUID;

public interface RetrySagaUseCase {
    SagaInstanceDto retry(UUID sagaId);
}
