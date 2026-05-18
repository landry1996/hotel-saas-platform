package com.toltect.hotelplatform.staff.application.service;

import com.toltect.hotelplatform.staff.application.command.RegisterStaffCommand;
import com.toltect.hotelplatform.staff.application.dto.StaffMemberDto;
import com.toltect.hotelplatform.staff.domain.model.StaffMember;
import com.toltect.hotelplatform.staff.domain.model.StaffRole;
import com.toltect.hotelplatform.staff.domain.model.StaffStatus;
import com.toltect.hotelplatform.staff.domain.port.in.RegisterStaffUseCase;
import com.toltect.hotelplatform.staff.domain.port.in.StaffQueryUseCase;
import com.toltect.hotelplatform.staff.domain.port.in.UpdateStaffStatusUseCase;
import com.toltect.hotelplatform.staff.domain.port.out.LoadStaffMemberPort;
import com.toltect.hotelplatform.staff.domain.port.out.SaveStaffMemberPort;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class StaffApplicationService implements RegisterStaffUseCase, UpdateStaffStatusUseCase, StaffQueryUseCase {
    private final SaveStaffMemberPort savePort;
    private final LoadStaffMemberPort loadPort;

    public StaffApplicationService(SaveStaffMemberPort savePort, LoadStaffMemberPort loadPort) {
        this.savePort = savePort;
        this.loadPort = loadPort;
    }

    @Override
    public StaffMemberDto register(RegisterStaffCommand command) {
        OffsetDateTime now = OffsetDateTime.now();
        StaffMember member = new StaffMember(UUID.randomUUID(), command.firstName(), command.lastName(),
                command.email(), command.phone(), command.role(), StaffStatus.ACTIVE, now, now);
        return toDto(savePort.save(member));
    }

    @Override
    public StaffMemberDto updateStatus(UUID staffId, StaffStatus newStatus) {
        StaffMember existing = loadPort.loadById(staffId)
                .orElseThrow(() -> new NotFoundException("Membre du personnel introuvable : " + staffId));
        StaffMember updated = new StaffMember(existing.id(), existing.firstName(), existing.lastName(),
                existing.email(), existing.phone(), existing.role(), newStatus, existing.createdAt(), OffsetDateTime.now());
        return toDto(savePort.save(updated));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<StaffMemberDto> findById(UUID id) {
        return loadPort.loadById(id).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StaffMemberDto> findAll() {
        return loadPort.loadAll().stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StaffMemberDto> findByRole(StaffRole role) {
        return loadPort.loadByRole(role).stream().map(this::toDto).toList();
    }

    private StaffMemberDto toDto(StaffMember m) {
        return new StaffMemberDto(m.id(), m.firstName(), m.lastName(), m.email(), m.phone(),
                m.role(), m.status(), m.createdAt(), m.updatedAt());
    }
}
