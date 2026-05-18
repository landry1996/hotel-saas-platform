package com.toltect.hotelplatform.identity.domain.port.out;

import com.toltect.hotelplatform.identity.domain.model.PlatformUserAccount;

import java.util.Optional;

public interface LoadPlatformUserAccountPort {

    Optional<PlatformUserAccount> loadByEmail(String email);
}
