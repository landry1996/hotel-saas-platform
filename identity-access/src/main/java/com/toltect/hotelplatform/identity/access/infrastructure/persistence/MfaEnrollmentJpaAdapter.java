package com.toltect.hotelplatform.identity.access.infrastructure.persistence;

import com.toltect.hotelplatform.identity.access.domain.model.MfaEnrollment;
import com.toltect.hotelplatform.identity.access.domain.port.out.SaveMfaEnrollmentPort;
import com.toltect.hotelplatform.identity.access.infrastructure.persistence.repository.MfaEnrollmentJpaRepository;
import org.springframework.stereotype.Component;

@Component
public class MfaEnrollmentJpaAdapter implements SaveMfaEnrollmentPort {
    private final MfaEnrollmentJpaRepository repository;
    private final IdentityPersistenceMapper mapper;
    public MfaEnrollmentJpaAdapter(MfaEnrollmentJpaRepository repository, IdentityPersistenceMapper mapper) {
        this.repository = repository; this.mapper = mapper;
    }
    @Override public MfaEnrollment save(MfaEnrollment enrollment) { return mapper.toDomain(repository.save(mapper.toEntity(enrollment))); }
}
