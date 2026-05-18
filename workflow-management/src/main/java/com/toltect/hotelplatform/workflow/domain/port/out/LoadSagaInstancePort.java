package com.toltect.hotelplatform.workflow.domain.port.out;

import com.toltect.hotelplatform.workflow.domain.model.SagaInstance;
import com.toltect.hotelplatform.workflow.domain.model.SagaState;
import com.toltect.hotelplatform.workflow.domain.model.SagaType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadSagaInstancePort {
    Optional<SagaInstance> loadById(UUID sagaId);
    List<SagaInstance> loadByCorrelationId(UUID correlationId);
    List<SagaInstance> loadByType(SagaType type);
    List<SagaInstance> loadByState(SagaState state);
    List<SagaInstance> loadAll();
}
