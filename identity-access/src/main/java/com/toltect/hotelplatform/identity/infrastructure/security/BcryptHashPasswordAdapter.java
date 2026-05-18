package com.toltect.hotelplatform.identity.infrastructure.security;

import com.toltect.hotelplatform.identity.domain.port.out.HashPasswordPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BcryptHashPasswordAdapter implements HashPasswordPort {

    private final PasswordEncoder passwordEncoder;

    public BcryptHashPasswordAdapter(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public String hash(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    @Override
    public boolean matches(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
}
