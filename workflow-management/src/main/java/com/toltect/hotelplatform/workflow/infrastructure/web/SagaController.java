package com.toltect.hotelplatform.workflow.infrastructure.web;

import com.toltect.hotelplatform.workflow.application.command.*;
import com.toltect.hotelplatform.workflow.application.dto.SagaInstanceDto;
import com.toltect.hotelplatform.workflow.domain.model.SagaState;
import com.toltect.hotelplatform.workflow.domain.model.SagaType;
import com.toltect.hotelplatform.workflow.domain.port.in.*;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sagas")
public class SagaController {

    private final StartCheckInSagaUseCase checkInSagaUseCase;
    private final StartBookingCancellationSagaUseCase cancellationSagaUseCase;
    private final StartPeriodClosingSagaUseCase periodClosingSagaUseCase;
    private final SagaQueryUseCase sagaQueryUseCase;
    private final RetrySagaUseCase retrySagaUseCase;

    public SagaController(StartCheckInSagaUseCase checkInSagaUseCase,
                          StartBookingCancellationSagaUseCase cancellationSagaUseCase,
                          StartPeriodClosingSagaUseCase periodClosingSagaUseCase,
                          SagaQueryUseCase sagaQueryUseCase,
                          RetrySagaUseCase retrySagaUseCase) {
        this.checkInSagaUseCase = checkInSagaUseCase;
        this.cancellationSagaUseCase = cancellationSagaUseCase;
        this.periodClosingSagaUseCase = periodClosingSagaUseCase;
        this.sagaQueryUseCase = sagaQueryUseCase;
        this.retrySagaUseCase = retrySagaUseCase;
    }

    // ── Saga triggers (manual) ────────────────────────────────────────────────

    @PostMapping("/check-in")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public SagaInstanceDto startCheckIn(@RequestBody StartCheckInSagaCommand command) {
        return checkInSagaUseCase.start(command);
    }

    @PostMapping("/booking-cancellation")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public SagaInstanceDto startCancellation(@RequestBody StartBookingCancellationSagaCommand command) {
        return cancellationSagaUseCase.start(command);
    }

    @PostMapping("/period-closing")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public SagaInstanceDto startPeriodClosing(@RequestBody StartPeriodClosingSagaCommand command) {
        return periodClosingSagaUseCase.start(command);
    }

    // ── Retry ─────────────────────────────────────────────────────────────────

    @PostMapping("/{sagaId}/retry")
    public SagaInstanceDto retry(@PathVariable UUID sagaId) {
        return retrySagaUseCase.retry(sagaId);
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    @GetMapping
    public List<SagaInstanceDto> listAll() {
        return sagaQueryUseCase.listAll();
    }

    @GetMapping("/{sagaId}")
    public SagaInstanceDto findById(@PathVariable UUID sagaId) {
        return sagaQueryUseCase.findById(sagaId)
                .orElseThrow(() -> new NotFoundException("Saga not found: " + sagaId));
    }

    @GetMapping("/correlation/{correlationId}")
    public List<SagaInstanceDto> findByCorrelation(@PathVariable UUID correlationId) {
        return sagaQueryUseCase.findByCorrelationId(correlationId);
    }

    @GetMapping("/by-type/{type}")
    public List<SagaInstanceDto> findByType(@PathVariable SagaType type) {
        return sagaQueryUseCase.findByType(type);
    }

    @GetMapping("/by-state/{state}")
    public List<SagaInstanceDto> findByState(@PathVariable SagaState state) {
        return sagaQueryUseCase.findByState(state);
    }
}
