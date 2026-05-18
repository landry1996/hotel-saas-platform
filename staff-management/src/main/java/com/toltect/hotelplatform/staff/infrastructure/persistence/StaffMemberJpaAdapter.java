package com.toltect.hotelplatform.staff.infrastructure.persistence;

import com.toltect.hotelplatform.staff.domain.model.StaffMember;
import com.toltect.hotelplatform.staff.domain.model.StaffRole;
import com.toltect.hotelplatform.staff.domain.port.out.LoadStaffMemberPort;
import com.toltect.hotelplatform.staff.domain.port.out.SaveStaffMemberPort;
import com.toltect.hotelplatform.staff.infrastructure.persistence.entity.StaffMemberJpaEntity;
import com.toltect.hotelplatform.staff.infrastructure.persistence.repository.StaffMemberJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class StaffMemberJpaAdapter implements SaveStaffMemberPort, LoadStaffMemberPort {
    private final StaffMemberJpaRepository repository;

    public StaffMemberJpaAdapter(StaffMemberJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public StaffMember save(StaffMember m) {
        return toDomain(repository.save(toEntity(m)));
    }

    @Override
    public Optional<StaffMember> loadById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<StaffMember> loadAll() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<StaffMember> loadByRole(StaffRole role) {
        return repository.findByRole(role).stream().map(this::toDomain).toList();
    }

    private StaffMember toDomain(StaffMemberJpaEntity e) {
        return new StaffMember(e.getId(), e.getFirstName(), e.getLastName(), e.getEmail(),
                e.getPhone(), e.getRole(), e.getStatus(), e.getCreatedAt(), e.getUpdatedAt());
    }

    private StaffMemberJpaEntity toEntity(StaffMember m) {
        StaffMemberJpaEntity e = new StaffMemberJpaEntity();
        e.setId(m.id()); e.setFirstName(m.firstName()); e.setLastName(m.lastName());
        e.setEmail(m.email()); e.setPhone(m.phone()); e.setRole(m.role()); e.setStatus(m.status());
        e.setCreatedAt(m.createdAt()); e.setUpdatedAt(m.updatedAt());
        return e;
    }
}
