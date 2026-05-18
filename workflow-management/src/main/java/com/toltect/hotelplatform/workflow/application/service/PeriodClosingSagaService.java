package com.toltect.hotelplatform.workflow.application.service;

import com.toltect.hotelplatform.workflow.application.command.StartPeriodClosingSagaCommand;
import com.toltect.hotelplatform.workflow.application.dto.SagaInstanceDto;
import com.toltect.hotelplatform.workflow.domain.port.in.StartPeriodClosingSagaUseCase;
import com.toltect.hotelplatform.workflow.domain.saga.periodclosing.PeriodClosingSaga;
import org.springframework.stereotype.Service;

@Service
public class PeriodClosingSagaService implements StartPeriodClosingSagaUseCase {

    private final PeriodClosingSaga periodClosingSaga;
    private final SagaMapper sagaMapper;

    public PeriodClosingSagaService(PeriodClosingSaga periodClosingSaga, SagaMapper sagaMapper) {
        this.periodClosingSaga = periodClosingSaga;
        this.sagaMapper = sagaMapper;
    }

    @Override
    public SagaInstanceDto start(StartPeriodClosingSagaCommand command) {
        var instance = periodClosingSaga.start(
                command.tenantId(),
                command.periodId(),
                command.requestedBy(),
                command.periodFrom(),
                command.periodTo(),
                command.tenantCode()
        );
        return sagaMapper.toDto(instance);
    }
}
