package com.toltect.hotelplatform.workflow.application.service;

import com.toltect.hotelplatform.workflow.application.dto.SagaInstanceDto;
import com.toltect.hotelplatform.workflow.domain.model.SagaState;
import com.toltect.hotelplatform.workflow.domain.model.SagaType;
import com.toltect.hotelplatform.workflow.domain.port.in.SagaQueryUseCase;
import com.toltect.hotelplatform.workflow.domain.port.out.LoadSagaInstancePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class SagaQueryService implements SagaQueryUseCase {

    private final LoadSagaInstancePort loadPort;
    private final SagaMapper sagaMapper;

    public SagaQueryService(LoadSagaInstancePort loadPort, SagaMapper sagaMapper) {
        this.loadPort = loadPort;
        this.sagaMapper = sagaMapper;
    }

    @Override
    public Optional<SagaInstanceDto> findById(UUID sagaId) {
        return loadPort.loadById(sagaId).map(sagaMapper::toDto);
    }

    @Override
    public List<SagaInstanceDto> findByCorrelationId(UUID correlationId) {
        return loadPort.loadByCorrelationId(correlationId).stream().map(sagaMapper::toDto).toList();
    }

    @Override
    public List<SagaInstanceDto> findByType(SagaType type) {
        return loadPort.loadByType(type).stream().map(sagaMapper::toDto).toList();
    }

    @Override
    public List<SagaInstanceDto> findByState(SagaState state) {
        return loadPort.loadByState(state).stream().map(sagaMapper::toDto).toList();
    }

    @Override
    public List<SagaInstanceDto> listAll() {
        return loadPort.loadAll().stream().map(sagaMapper::toDto).toList();
    }
}
