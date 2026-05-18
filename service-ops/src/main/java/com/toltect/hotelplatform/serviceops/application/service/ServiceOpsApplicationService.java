package com.toltect.hotelplatform.serviceops.application.service;

import com.toltect.hotelplatform.serviceops.application.command.CreateServiceRequestCommand;
import com.toltect.hotelplatform.serviceops.application.dto.ServiceRequestDto;
import com.toltect.hotelplatform.serviceops.domain.model.ServiceRequest;
import com.toltect.hotelplatform.serviceops.domain.model.ServiceRequestStatus;
import com.toltect.hotelplatform.serviceops.domain.port.in.CreateServiceRequestUseCase;
import com.toltect.hotelplatform.serviceops.domain.port.in.ServiceRequestQueryUseCase;
import com.toltect.hotelplatform.serviceops.domain.port.in.UpdateServiceRequestStatusUseCase;
import com.toltect.hotelplatform.serviceops.domain.port.out.LoadServiceRequestPort;
import com.toltect.hotelplatform.serviceops.domain.port.out.SaveServiceRequestPort;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class ServiceOpsApplicationService implements CreateServiceRequestUseCase,
        UpdateServiceRequestStatusUseCase, ServiceRequestQueryUseCase {

    private final SaveServiceRequestPort savePort;
    private final LoadServiceRequestPort loadPort;

    public ServiceOpsApplicationService(SaveServiceRequestPort savePort, LoadServiceRequestPort loadPort) {
        this.savePort = savePort;
        this.loadPort = loadPort;
    }

    @Override
    public ServiceRequestDto createRequest(CreateServiceRequestCommand command) {
        OffsetDateTime now = OffsetDateTime.now();
        ServiceRequest request = new ServiceRequest(
                UUID.randomUUID(), command.guestId(), command.roomNumber(),
                command.type(), ServiceRequestStatus.PENDING, command.notes(),
                null, now, null, now, now
        );
        return toDto(savePort.save(request));
    }

    @Override
    public ServiceRequestDto updateStatus(UUID requestId, ServiceRequestStatus newStatus) {
        ServiceRequest existing = loadPort.loadById(requestId)
                .orElseThrow(() -> new NotFoundException("Service request not found: " + requestId));
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime resolvedAt = (newStatus == ServiceRequestStatus.RESOLVED) ? now : existing.resolvedAt();
        ServiceRequest updated = new ServiceRequest(
                existing.id(), existing.guestId(), existing.roomNumber(),
                existing.type(), newStatus, existing.notes(),
                existing.assignedStaffId(), existing.requestedAt(), resolvedAt,
                existing.createdAt(), now
        );
        return toDto(savePort.save(updated));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ServiceRequestDto> findById(UUID id) {
        return loadPort.loadById(id).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceRequestDto> listAll() {
        return loadPort.loadAll().stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceRequestDto> listByStatus(ServiceRequestStatus status) {
        return loadPort.loadByStatus(status).stream().map(this::toDto).toList();
    }

    private ServiceRequestDto toDto(ServiceRequest r) {
        return new ServiceRequestDto(r.id(), r.guestId(), r.roomNumber(), r.type(), r.status(),
                r.notes(), r.assignedStaffId(), r.requestedAt(), r.resolvedAt(), r.createdAt(), r.updatedAt());
    }
}
