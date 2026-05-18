package com.toltect.hotelplatform.restaurant.infrastructure.web;

import com.toltect.hotelplatform.restaurant.application.command.CreateDiningReservationCommand;
import com.toltect.hotelplatform.restaurant.application.command.CreateDiningTableCommand;
import com.toltect.hotelplatform.restaurant.application.dto.DiningReservationDto;
import com.toltect.hotelplatform.restaurant.application.dto.DiningTableDto;
import com.toltect.hotelplatform.restaurant.domain.port.in.CancelDiningReservationUseCase;
import com.toltect.hotelplatform.restaurant.domain.port.in.CreateDiningReservationUseCase;
import com.toltect.hotelplatform.restaurant.domain.port.in.CreateDiningTableUseCase;
import com.toltect.hotelplatform.restaurant.domain.port.in.RestaurantQueryUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/restaurant")
public class RestaurantController {

    private final CreateDiningTableUseCase createTableUseCase;
    private final CreateDiningReservationUseCase createReservationUseCase;
    private final CancelDiningReservationUseCase cancelReservationUseCase;
    private final RestaurantQueryUseCase queryUseCase;

    public RestaurantController(CreateDiningTableUseCase createTableUseCase,
                                 CreateDiningReservationUseCase createReservationUseCase,
                                 CancelDiningReservationUseCase cancelReservationUseCase,
                                 RestaurantQueryUseCase queryUseCase) {
        this.createTableUseCase = createTableUseCase;
        this.createReservationUseCase = createReservationUseCase;
        this.cancelReservationUseCase = cancelReservationUseCase;
        this.queryUseCase = queryUseCase;
    }

    @PostMapping("/tables")
    @ResponseStatus(HttpStatus.CREATED)
    public DiningTableDto createTable(@Valid @RequestBody CreateDiningTableCommand command) {
        return createTableUseCase.createTable(command);
    }

    @GetMapping("/tables/{id}")
    public ResponseEntity<DiningTableDto> getTable(@PathVariable UUID id) {
        return queryUseCase.getTableById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/tables")
    public List<DiningTableDto> listTables() {
        return queryUseCase.listTables();
    }

    @PostMapping("/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    public DiningReservationDto createReservation(@Valid @RequestBody CreateDiningReservationCommand command) {
        return createReservationUseCase.createReservation(command);
    }

    @PostMapping("/reservations/{id}/cancel")
    public DiningReservationDto cancelReservation(@PathVariable UUID id) {
        return cancelReservationUseCase.cancel(id);
    }

    @GetMapping("/reservations")
    public List<DiningReservationDto> listReservations() {
        return queryUseCase.listReservations();
    }
}
