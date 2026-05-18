package com.toltect.hotelplatform.restaurant.application.service;

import com.toltect.hotelplatform.restaurant.application.command.CreateDiningReservationCommand;
import com.toltect.hotelplatform.restaurant.application.command.CreateDiningTableCommand;
import com.toltect.hotelplatform.restaurant.application.dto.DiningReservationDto;
import com.toltect.hotelplatform.restaurant.application.dto.DiningTableDto;
import com.toltect.hotelplatform.restaurant.domain.model.DiningReservation;
import com.toltect.hotelplatform.restaurant.domain.model.DiningReservationStatus;
import com.toltect.hotelplatform.restaurant.domain.model.DiningTable;
import com.toltect.hotelplatform.restaurant.domain.model.TableStatus;
import com.toltect.hotelplatform.restaurant.domain.port.in.CancelDiningReservationUseCase;
import com.toltect.hotelplatform.restaurant.domain.port.in.CreateDiningReservationUseCase;
import com.toltect.hotelplatform.restaurant.domain.port.in.CreateDiningTableUseCase;
import com.toltect.hotelplatform.restaurant.domain.port.in.RestaurantQueryUseCase;
import com.toltect.hotelplatform.restaurant.domain.port.out.LoadDiningReservationPort;
import com.toltect.hotelplatform.restaurant.domain.port.out.LoadDiningTablePort;
import com.toltect.hotelplatform.restaurant.domain.port.out.SaveDiningReservationPort;
import com.toltect.hotelplatform.restaurant.domain.port.out.SaveDiningTablePort;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class RestaurantApplicationService implements CreateDiningTableUseCase,
        CreateDiningReservationUseCase, CancelDiningReservationUseCase, RestaurantQueryUseCase {

    private final SaveDiningTablePort saveTablePort;
    private final LoadDiningTablePort loadTablePort;
    private final SaveDiningReservationPort saveReservationPort;
    private final LoadDiningReservationPort loadReservationPort;

    public RestaurantApplicationService(SaveDiningTablePort saveTablePort, LoadDiningTablePort loadTablePort,
                                         SaveDiningReservationPort saveReservationPort,
                                         LoadDiningReservationPort loadReservationPort) {
        this.saveTablePort = saveTablePort;
        this.loadTablePort = loadTablePort;
        this.saveReservationPort = saveReservationPort;
        this.loadReservationPort = loadReservationPort;
    }

    @Override
    public DiningTableDto createTable(CreateDiningTableCommand command) {
        OffsetDateTime now = OffsetDateTime.now();
        DiningTable table = new DiningTable(UUID.randomUUID(), command.tableNumber(),
                command.capacity(), TableStatus.AVAILABLE, command.location(), now, now);
        return toDto(saveTablePort.save(table));
    }

    @Override
    public DiningReservationDto createReservation(CreateDiningReservationCommand command) {
        OffsetDateTime now = OffsetDateTime.now();
        DiningReservation reservation = new DiningReservation(UUID.randomUUID(), command.tableId(),
                command.guestId(), command.partySize(), DiningReservationStatus.CONFIRMED,
                command.reservedAt(), command.specialRequests(), now, now);
        return toDto(saveReservationPort.save(reservation));
    }

    @Override
    public DiningReservationDto cancel(UUID reservationId) {
        DiningReservation existing = loadReservationPort.loadById(reservationId)
                .orElseThrow(() -> new NotFoundException("Dining reservation not found: " + reservationId));
        OffsetDateTime now = OffsetDateTime.now();
        DiningReservation cancelled = new DiningReservation(existing.id(), existing.tableId(),
                existing.guestId(), existing.partySize(), DiningReservationStatus.CANCELLED,
                existing.reservedAt(), existing.specialRequests(), existing.createdAt(), now);
        return toDto(saveReservationPort.save(cancelled));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DiningTableDto> getTableById(UUID id) {
        return loadTablePort.loadById(id).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DiningTableDto> listTables() {
        return loadTablePort.loadAll().stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DiningReservationDto> listReservations() {
        return loadReservationPort.loadAll().stream().map(this::toDto).toList();
    }

    private DiningTableDto toDto(DiningTable t) {
        return new DiningTableDto(t.id(), t.tableNumber(), t.capacity(), t.status(),
                t.location(), t.createdAt(), t.updatedAt());
    }

    private DiningReservationDto toDto(DiningReservation r) {
        return new DiningReservationDto(r.id(), r.tableId(), r.guestId(), r.partySize(),
                r.status(), r.reservedAt(), r.specialRequests(), r.createdAt(), r.updatedAt());
    }
}
