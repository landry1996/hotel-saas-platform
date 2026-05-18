package com.toltect.hotelplatform.journey.application.service;

import com.toltect.hotelplatform.booking.domain.port.in.CheckOutUseCase;
import com.toltect.hotelplatform.journey.application.command.RequestMobileCheckOutCommand;
import com.toltect.hotelplatform.journey.application.dto.DigitalCheckOutDto;
import com.toltect.hotelplatform.journey.domain.event.DigitalCheckOutConfirmedEvent;
import com.toltect.hotelplatform.journey.domain.model.DigitalCheckOut;
import com.toltect.hotelplatform.journey.domain.model.DigitalCheckOutStatus;
import com.toltect.hotelplatform.journey.domain.port.in.MobileCheckOutUseCase;
import com.toltect.hotelplatform.journey.domain.port.out.LoadDigitalCheckOutPort;
import com.toltect.hotelplatform.journey.domain.port.out.SaveDigitalCheckOutPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@Transactional
public class MobileCheckOutService implements MobileCheckOutUseCase {

    private final SaveDigitalCheckOutPort savePort;
    private final LoadDigitalCheckOutPort loadPort;
    private final CheckOutUseCase checkOutUseCase;
    private final ApplicationEventPublisher eventPublisher;

    public MobileCheckOutService(SaveDigitalCheckOutPort savePort,
                                 LoadDigitalCheckOutPort loadPort,
                                 CheckOutUseCase checkOutUseCase,
                                 ApplicationEventPublisher eventPublisher) {
        this.savePort = savePort;
        this.loadPort = loadPort;
        this.checkOutUseCase = checkOutUseCase;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public DigitalCheckOutDto requestCheckOut(RequestMobileCheckOutCommand command) {
        OffsetDateTime now = OffsetDateTime.now();
        DigitalCheckOut checkOut = new DigitalCheckOut(
                UUID.randomUUID(),
                command.reservationId(),
                command.guestId(),
                DigitalCheckOutStatus.REQUESTED,
                command.requestedCheckoutTime(),
                command.feedbackNote(),
                now,
                null,
                now
        );
        return toDto(savePort.save(checkOut));
    }

    @Override
    public DigitalCheckOutDto confirmCheckOut(UUID checkOutId) {
        DigitalCheckOut checkOut = loadPort.loadById(checkOutId)
                .orElseThrow(() -> new IllegalArgumentException("CheckOut not found: " + checkOutId));

        OffsetDateTime now = OffsetDateTime.now();
        DigitalCheckOut confirmed = new DigitalCheckOut(
                checkOut.id(),
                checkOut.reservationId(),
                checkOut.guestId(),
                DigitalCheckOutStatus.CONFIRMED,
                checkOut.requestedCheckoutTime(),
                checkOut.feedbackNote(),
                checkOut.requestedAt(),
                now,
                checkOut.createdAt()
        );
        DigitalCheckOut saved = savePort.save(confirmed);

        checkOutUseCase.checkOut(saved.reservationId());

        eventPublisher.publishEvent(new DigitalCheckOutConfirmedEvent(
                saved.id(), saved.reservationId(), saved.guestId(), Instant.now()));

        return toDto(saved);
    }

    private DigitalCheckOutDto toDto(DigitalCheckOut c) {
        return new DigitalCheckOutDto(c.id(), c.reservationId(), c.guestId(), c.status(),
                c.requestedCheckoutTime(), c.feedbackNote(), c.requestedAt(), c.confirmedAt(), c.createdAt());
    }
}
