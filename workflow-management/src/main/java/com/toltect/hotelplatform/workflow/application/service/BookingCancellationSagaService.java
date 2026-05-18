package com.toltect.hotelplatform.workflow.application.service;

import com.toltect.hotelplatform.workflow.application.command.StartBookingCancellationSagaCommand;
import com.toltect.hotelplatform.workflow.application.dto.SagaInstanceDto;
import com.toltect.hotelplatform.workflow.domain.port.in.StartBookingCancellationSagaUseCase;
import com.toltect.hotelplatform.workflow.domain.saga.cancellation.BookingCancellationSaga;
import org.springframework.stereotype.Service;

@Service
public class BookingCancellationSagaService implements StartBookingCancellationSagaUseCase {

    private final BookingCancellationSaga cancellationSaga;
    private final SagaMapper sagaMapper;

    public BookingCancellationSagaService(BookingCancellationSaga cancellationSaga, SagaMapper sagaMapper) {
        this.cancellationSaga = cancellationSaga;
        this.sagaMapper = sagaMapper;
    }

    @Override
    public SagaInstanceDto start(StartBookingCancellationSagaCommand command) {
        var instance = cancellationSaga.start(
                command.reservationId(),
                command.guestId(),
                command.cancellationReason(),
                command.pointsEarned(),
                command.tenantCode()
        );
        return sagaMapper.toDto(instance);
    }
}
