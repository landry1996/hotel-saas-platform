package com.toltect.hotelplatform.concierge.application.service;

import com.toltect.hotelplatform.concierge.application.command.CreateConciergeRequestCommand;
import com.toltect.hotelplatform.concierge.application.dto.ConciergeRequestDto;
import com.toltect.hotelplatform.concierge.domain.model.ConciergeRequest;
import com.toltect.hotelplatform.concierge.domain.model.ConciergeRequestStatus;
import com.toltect.hotelplatform.concierge.domain.port.in.*;
import com.toltect.hotelplatform.concierge.domain.port.out.LoadConciergeRequestPort;
import com.toltect.hotelplatform.concierge.domain.port.out.SaveConciergeRequestPort;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class ConciergeApplicationService implements CreateConciergeRequestUseCase,
        AssignConciergeRequestUseCase, CompleteConciergeRequestUseCase, ConciergeQueryUseCase {

    private final SaveConciergeRequestPort savePort;
    private final LoadConciergeRequestPort loadPort;

    @Override
    public ConciergeRequestDto createRequest(CreateConciergeRequestCommand command) {
        OffsetDateTime now = OffsetDateTime.now();
        ConciergeRequest request = new ConciergeRequest(UUID.randomUUID(), command.guestId(),
                command.type(), ConciergeRequestStatus.PENDING, command.details(),
                null, null, now, null, now, now);
        return toDto(savePort.save(request));
    }

    @Override
    public ConciergeRequestDto assign(UUID requestId, UUID staffId) {
        ConciergeRequest existing = load(requestId);
        OffsetDateTime now = OffsetDateTime.now();
        ConciergeRequest assigned = new ConciergeRequest(existing.id(), existing.guestId(), existing.type(),
                ConciergeRequestStatus.ASSIGNED, existing.details(), staffId, existing.resolution(),
                existing.requestedAt(), existing.completedAt(), existing.createdAt(), now);
        return toDto(savePort.save(assigned));
    }

    @Override
    public ConciergeRequestDto complete(UUID requestId, String resolution) {
        ConciergeRequest existing = load(requestId);
        OffsetDateTime now = OffsetDateTime.now();
        ConciergeRequest completed = new ConciergeRequest(existing.id(), existing.guestId(), existing.type(),
                ConciergeRequestStatus.COMPLETED, existing.details(), existing.assignedStaffId(),
                resolution, existing.requestedAt(), now, existing.createdAt(), now);
        return toDto(savePort.save(completed));
    }

    @Override
    public ConciergeRequestDto cancel(UUID requestId) {
        ConciergeRequest existing = load(requestId);
        OffsetDateTime now = OffsetDateTime.now();
        ConciergeRequest cancelled = new ConciergeRequest(existing.id(), existing.guestId(), existing.type(),
                ConciergeRequestStatus.CANCELLED, existing.details(), existing.assignedStaffId(),
                existing.resolution(), existing.requestedAt(), existing.completedAt(), existing.createdAt(), now);
        return toDto(savePort.save(cancelled));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ConciergeRequestDto> findById(UUID id) {
        return loadPort.loadById(id).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConciergeRequestDto> listAll() {
        return loadPort.loadAll().stream().map(this::toDto).toList();
    }

    private ConciergeRequest load(UUID id) {
        return loadPort.loadById(id)
                .orElseThrow(() -> new NotFoundException("Concierge request not found: " + id));
    }

    private ConciergeRequestDto toDto(ConciergeRequest r) {
        return new ConciergeRequestDto(r.id(), r.guestId(), r.type(), r.status(), r.details(),
                r.assignedStaffId(), r.resolution(), r.requestedAt(), r.completedAt(), r.createdAt(), r.updatedAt());
    }
}
