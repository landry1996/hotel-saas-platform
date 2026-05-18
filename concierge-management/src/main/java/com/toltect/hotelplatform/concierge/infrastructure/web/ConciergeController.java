package com.toltect.hotelplatform.concierge.infrastructure.web;

import com.toltect.hotelplatform.concierge.application.command.CreateConciergeRequestCommand;
import com.toltect.hotelplatform.concierge.application.dto.ConciergeRequestDto;
import com.toltect.hotelplatform.concierge.domain.port.in.*;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/concierge/requests")
@RequiredArgsConstructor
public class ConciergeController {

    private final CreateConciergeRequestUseCase createUseCase;
    private final AssignConciergeRequestUseCase assignUseCase;
    private final CompleteConciergeRequestUseCase completeUseCase;
    private final ConciergeQueryUseCase queryUseCase;


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ConciergeRequestDto create(@Valid @RequestBody CreateConciergeRequestCommand command) {
        return createUseCase.createRequest(command);
    }

    @GetMapping
    public List<ConciergeRequestDto> listAll() {
        return queryUseCase.listAll();
    }

    @GetMapping("/{id}")
    public ConciergeRequestDto getById(@PathVariable UUID id) {
        return queryUseCase.findById(id)
                .orElseThrow(() -> new NotFoundException("Concierge request not found: " + id));
    }

    @PatchMapping("/{id}/assign")
    public ConciergeRequestDto assign(@PathVariable UUID id, @RequestParam UUID staffId) {
        return assignUseCase.assign(id, staffId);
    }

    @PostMapping("/{id}/complete")
    public ConciergeRequestDto complete(@PathVariable UUID id,
                                         @RequestParam(required = false) String resolution) {
        return completeUseCase.complete(id, resolution);
    }

    @PostMapping("/{id}/cancel")
    public ConciergeRequestDto cancel(@PathVariable UUID id) {
        return completeUseCase.cancel(id);
    }
}
