package com.toltect.hotelplatform.serviceops.infrastructure.web;

import com.toltect.hotelplatform.serviceops.application.command.CreateServiceRequestCommand;
import com.toltect.hotelplatform.serviceops.application.dto.ServiceRequestDto;
import com.toltect.hotelplatform.serviceops.domain.model.ServiceRequestStatus;
import com.toltect.hotelplatform.serviceops.domain.port.in.CreateServiceRequestUseCase;
import com.toltect.hotelplatform.serviceops.domain.port.in.ServiceRequestQueryUseCase;
import com.toltect.hotelplatform.serviceops.domain.port.in.UpdateServiceRequestStatusUseCase;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/service-requests")
public class ServiceOpsController {

    private final CreateServiceRequestUseCase createUseCase;
    private final UpdateServiceRequestStatusUseCase updateStatusUseCase;
    private final ServiceRequestQueryUseCase queryUseCase;

    public ServiceOpsController(CreateServiceRequestUseCase createUseCase,
                                 UpdateServiceRequestStatusUseCase updateStatusUseCase,
                                 ServiceRequestQueryUseCase queryUseCase) {
        this.createUseCase = createUseCase;
        this.updateStatusUseCase = updateStatusUseCase;
        this.queryUseCase = queryUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceRequestDto create(@Valid @RequestBody CreateServiceRequestCommand command) {
        return createUseCase.createRequest(command);
    }

    @GetMapping
    public List<ServiceRequestDto> list(@RequestParam(required = false) ServiceRequestStatus status) {
        if (status != null) return queryUseCase.listByStatus(status);
        return queryUseCase.listAll();
    }

    @GetMapping("/{id}")
    public ServiceRequestDto getById(@PathVariable UUID id) {
        return queryUseCase.findById(id)
                .orElseThrow(() -> new NotFoundException("Service request not found: " + id));
    }

    @PatchMapping("/{id}/status")
    public ServiceRequestDto updateStatus(@PathVariable UUID id,
                                           @RequestParam ServiceRequestStatus status) {
        return updateStatusUseCase.updateStatus(id, status);
    }
}
