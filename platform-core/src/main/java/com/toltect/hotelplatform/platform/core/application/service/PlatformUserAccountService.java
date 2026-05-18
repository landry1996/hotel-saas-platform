package com.toltect.hotelplatform.platform.core.application.service;

import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.PlatformUserJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@Transactional
public class PlatformUserAccountService {

    private final PlatformUserJpaRepository repository;

    public PlatformUserAccountService(PlatformUserJpaRepository repository) {
        this.repository = repository;
    }

    public void recordLogin(UUID userId) {
        repository.findById(userId).ifPresent(user -> {
            user.setLastLoginAt(OffsetDateTime.now());
            repository.save(user);
        });
    }

    public void markEmailVerified(UUID userId) {
        repository.findById(userId).ifPresent(user -> {
            user.setEmailVerifiedAt(OffsetDateTime.now());
            repository.save(user);
        });
    }

    public void markPhoneVerified(UUID userId) {
        repository.findById(userId).ifPresent(user -> {
            user.setPhoneVerifiedAt(OffsetDateTime.now());
            repository.save(user);
        });
    }
}
