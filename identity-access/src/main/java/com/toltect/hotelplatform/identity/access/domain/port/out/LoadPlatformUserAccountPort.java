package com.toltect.hotelplatform.identity.access.domain.port.out;

import com.toltect.hotelplatform.identity.domain.model.PlatformUserAccount;

import java.util.Optional;
import java.util.UUID;

public interface LoadPlatformUserAccountPort {
    Optional<PlatformUserAccount> loadByEmail(String email);
    Optional<PlatformUserAccount> loadById(UUID id);
}
