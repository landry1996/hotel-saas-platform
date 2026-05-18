package com.toltect.hotelplatform.technical.security;

import com.toltect.hotelplatform.technical.security.jwt.JwtPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class SecurityFacade {

    public Optional<String> currentUserIdentifier() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof JwtPrincipal jwtPrincipal) {
            return Optional.ofNullable(jwtPrincipal.email());
        }
        if (principal instanceof String raw && !"anonymousUser".equals(raw)) {
            return Optional.of(raw);
        }
        return Optional.empty();
    }
}
