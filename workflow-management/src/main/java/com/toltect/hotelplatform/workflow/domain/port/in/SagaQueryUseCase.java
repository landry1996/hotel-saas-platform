package com.toltect.hotelplatform.workflow.domain.port.in;

import com.toltect.hotelplatform.workflow.application.dto.SagaInstanceDto;
import com.toltect.hotelplatform.workflow.domain.model.SagaState;
import com.toltect.hotelplatform.workflow.domain.model.SagaType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SagaQueryUseCase {
    Optional<SagaInstanceDto> findById(UUID sagaId);
    List<SagaInstanceDto> findByCorrelationId(UUID correlationId);
    List<SagaInstanceDto> findByType(SagaType type);
    List<SagaInstanceDto> findByState(SagaState state);
    List<SagaInstanceDto> listAll();
}
