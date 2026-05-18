package com.toltect.hotelplatform.journey.application.service;

import com.toltect.hotelplatform.booking.domain.port.in.CheckInUseCase;
import com.toltect.hotelplatform.journey.application.command.SubmitMobileCheckInCommand;
import com.toltect.hotelplatform.journey.application.dto.DigitalCheckInDto;
import com.toltect.hotelplatform.journey.domain.event.DigitalCheckInConfirmedEvent;
import com.toltect.hotelplatform.journey.domain.model.DigitalCheckIn;
import com.toltect.hotelplatform.journey.domain.model.DigitalCheckInStatus;
import com.toltect.hotelplatform.journey.domain.port.in.MobileCheckInUseCase;
import com.toltect.hotelplatform.journey.domain.port.out.LoadDigitalCheckInPort;
import com.toltect.hotelplatform.journey.domain.port.out.SaveDigitalCheckInPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@Transactional
public class MobileCheckInService implements MobileCheckInUseCase {

    private final SaveDigitalCheckInPort savePort;
    private final LoadDigitalCheckInPort loadPort;
    private final CheckInUseCase checkInUseCase;
    private final ApplicationEventPublisher eventPublisher;

    public MobileCheckInService(SaveDigitalCheckInPort savePort,
                                LoadDigitalCheckInPort loadPort,
                                CheckInUseCase checkInUseCase,
                                ApplicationEventPublisher eventPublisher) {
        this.savePort = savePort;
        this.loadPort = loadPort;
        this.checkInUseCase = checkInUseCase;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public DigitalCheckInDto submitCheckIn(SubmitMobileCheckInCommand command) {
        OffsetDateTime now = OffsetDateTime.now();
        DigitalCheckIn checkIn = new DigitalCheckIn(
                UUID.randomUUID(),
                command.reservationId(),
                command.guestId(),
                DigitalCheckInStatus.PENDING,
                command.estimatedArrivalTime(),
                command.documentVerified(),
                command.preferenceNotes(),
                now,
                null,
                now
        );
        return toDto(savePort.save(checkIn));
    }

    @Override
    public DigitalCheckInDto confirmCheckIn(UUID checkInId) {
        DigitalCheckIn checkIn = loadPort.loadById(checkInId)
                .orElseThrow(() -> new IllegalArgumentException("CheckIn not found: " + checkInId));

        OffsetDateTime now = OffsetDateTime.now();
        DigitalCheckIn confirmed = new DigitalCheckIn(
                checkIn.id(),
                checkIn.reservationId(),
                checkIn.guestId(),
                DigitalCheckInStatus.CONFIRMED,
                checkIn.estimatedArrivalTime(),
                checkIn.documentVerified(),
                checkIn.preferenceNotes(),
                checkIn.submittedAt(),
                now,
                checkIn.createdAt()
        );
        DigitalCheckIn saved = savePort.save(confirmed);

        checkInUseCase.checkIn(saved.reservationId());

        eventPublisher.publishEvent(new DigitalCheckInConfirmedEvent(
                saved.id(), saved.reservationId(), saved.guestId(), Instant.now()));

        return toDto(saved);
    }

    @Override
    public DigitalCheckInDto cancelCheckIn(UUID checkInId) {
        DigitalCheckIn checkIn = loadPort.loadById(checkInId)
                .orElseThrow(() -> new IllegalArgumentException("CheckIn not found: " + checkInId));

        DigitalCheckIn cancelled = new DigitalCheckIn(
                checkIn.id(),
                checkIn.reservationId(),
                checkIn.guestId(),
                DigitalCheckInStatus.CANCELLED,
                checkIn.estimatedArrivalTime(),
                checkIn.documentVerified(),
                checkIn.preferenceNotes(),
                checkIn.submittedAt(),
                checkIn.confirmedAt(),
                checkIn.createdAt()
        );
        return toDto(savePort.save(cancelled));
    }

    private DigitalCheckInDto toDto(DigitalCheckIn c) {
        return new DigitalCheckInDto(c.id(), c.reservationId(), c.guestId(), c.status(),
                c.estimatedArrivalTime(), c.documentVerified(), c.preferenceNotes(),
                c.submittedAt(), c.confirmedAt(), c.createdAt());
    }
}
