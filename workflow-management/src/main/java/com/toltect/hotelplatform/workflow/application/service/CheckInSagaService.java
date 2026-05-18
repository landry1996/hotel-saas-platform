package com.toltect.hotelplatform.workflow.application.service;

import com.toltect.hotelplatform.workflow.application.command.StartCheckInSagaCommand;
import com.toltect.hotelplatform.workflow.application.dto.SagaInstanceDto;
import com.toltect.hotelplatform.workflow.domain.port.in.StartCheckInSagaUseCase;
import com.toltect.hotelplatform.workflow.domain.saga.checkin.CheckInSaga;
import org.springframework.stereotype.Service;

@Service
public class CheckInSagaService implements StartCheckInSagaUseCase {

    private final CheckInSaga checkInSaga;
    private final SagaMapper sagaMapper;

    public CheckInSagaService(CheckInSaga checkInSaga, SagaMapper sagaMapper) {
        this.checkInSaga = checkInSaga;
        this.sagaMapper = sagaMapper;
    }

    @Override
    public SagaInstanceDto start(StartCheckInSagaCommand command) {
        var instance = checkInSaga.start(
                command.reservationId(),
                command.stayId(),
                command.guestId(),
                command.amount(),
                command.currency(),
                command.tenantCode()
        );
        return sagaMapper.toDto(instance);
    }
}
