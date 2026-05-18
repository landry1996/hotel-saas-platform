package com.toltect.hotelplatform.workflow.application.service;

import com.toltect.hotelplatform.workflow.application.dto.SagaInstanceDto;
import com.toltect.hotelplatform.workflow.domain.model.SagaInstance;
import com.toltect.hotelplatform.workflow.domain.model.SagaType;
import com.toltect.hotelplatform.workflow.domain.port.in.RetrySagaUseCase;
import com.toltect.hotelplatform.workflow.domain.port.out.LoadSagaInstancePort;
import com.toltect.hotelplatform.workflow.domain.saga.cancellation.BookingCancellationSaga;
import com.toltect.hotelplatform.workflow.domain.saga.checkin.CheckInSaga;
import com.toltect.hotelplatform.workflow.domain.saga.periodclosing.PeriodClosingSaga;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class RetrySagaService implements RetrySagaUseCase {

    private final LoadSagaInstancePort loadPort;
    private final CheckInSaga checkInSaga;
    private final BookingCancellationSaga cancellationSaga;
    private final PeriodClosingSaga periodClosingSaga;
    private final SagaMapper sagaMapper;

    public RetrySagaService(LoadSagaInstancePort loadPort,
                             CheckInSaga checkInSaga,
                             BookingCancellationSaga cancellationSaga,
                             PeriodClosingSaga periodClosingSaga,
                             SagaMapper sagaMapper) {
        this.loadPort = loadPort;
        this.checkInSaga = checkInSaga;
        this.cancellationSaga = cancellationSaga;
        this.periodClosingSaga = periodClosingSaga;
        this.sagaMapper = sagaMapper;
    }

    @Override
    public SagaInstanceDto retry(UUID sagaId) {
        SagaInstance saga = loadPort.loadById(sagaId)
                .orElseThrow(() -> new IllegalArgumentException("Saga not found: " + sagaId));

        SagaInstance result = switch (saga.type()) {
            case CHECK_IN -> checkInSaga.resume(saga);
            case BOOKING_CANCELLATION -> cancellationSaga.resume(saga);
            case PERIOD_CLOSING -> periodClosingSaga.resume(saga);
        };
        return sagaMapper.toDto(result);
    }
}
