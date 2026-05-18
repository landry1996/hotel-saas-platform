package com.toltect.hotelplatform.identity.application.service;

import com.toltect.hotelplatform.identity.application.command.PlatformLoginCommand;
import com.toltect.hotelplatform.identity.application.dto.AuthTokenResponse;
import com.toltect.hotelplatform.identity.application.port.in.PlatformLoginUseCase;
import com.toltect.hotelplatform.identity.domain.model.PlatformUserAccount;
import com.toltect.hotelplatform.identity.domain.port.out.HashPasswordPort;
import com.toltect.hotelplatform.identity.domain.port.out.LoadPlatformUserAccountPort;
import com.toltect.hotelplatform.identity.domain.port.out.LoadUserTenantRolesPort;
import com.toltect.hotelplatform.platform.core.domain.model.PlatformRole;
import com.toltect.hotelplatform.platform.core.domain.model.UserStatus;
import com.toltect.hotelplatform.shared.kernel.exception.UnauthorizedException;
import com.toltect.hotelplatform.technical.security.jwt.JwtTokenService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class PlatformAuthenticationService implements PlatformLoginUseCase {

    private final LoadPlatformUserAccountPort loadPlatformUserAccountPort;
    private final LoadUserTenantRolesPort loadUserTenantRolesPort;
    private final HashPasswordPort hashPasswordPort;
    private final JwtTokenService jwtTokenService;

    public PlatformAuthenticationService(LoadPlatformUserAccountPort loadPlatformUserAccountPort,
                                         LoadUserTenantRolesPort loadUserTenantRolesPort,
                                         HashPasswordPort hashPasswordPort,
                                         JwtTokenService jwtTokenService) {
        this.loadPlatformUserAccountPort = loadPlatformUserAccountPort;
        this.loadUserTenantRolesPort = loadUserTenantRolesPort;
        this.hashPasswordPort = hashPasswordPort;
        this.jwtTokenService = jwtTokenService;
    }

    @Override
    @Transactional(readOnly = true)
    public AuthTokenResponse login(PlatformLoginCommand command) {
        PlatformUserAccount account = loadPlatformUserAccountPort.loadByEmail(command.email().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
        if (account.status() == UserStatus.LOCKED || account.status() == UserStatus.DISABLED) {
            throw new UnauthorizedException("Account is not active");
        }
        if (!hashPasswordPort.matches(command.password(), account.passwordHash())) {
            throw new UnauthorizedException("Invalid credentials");
        }
        List<String> tenantRoleCodes = loadUserTenantRolesPort.loadRoleCodes(account.id(), command.tenantCode());
        List<String> platformRoleCodes = loadUserTenantRolesPort.loadPlatformRoles(account.id());

        // Platform-level users are granted access even without a direct tenant membership
        if (tenantRoleCodes.isEmpty() && platformRoleCodes.isEmpty()) {
            throw new UnauthorizedException("Access denied for this tenant");
        }

        List<String> tenantAuthorities = tenantRoleCodes.stream()
                .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role.toUpperCase(Locale.ROOT))
                .toList();
        List<String> platformAuthorities = platformRoleCodes.stream()
                .map(PlatformAuthenticationService::toPlatformAuthority)
                .toList();
        List<String> authorities = java.util.stream.Stream
                .concat(tenantAuthorities.stream(), platformAuthorities.stream())
                .distinct()
                .toList();

        String token = jwtTokenService.generateToken(account.id().toString(), account.email(), command.tenantCode(), authorities);
        return new AuthTokenResponse(token, "Bearer", command.tenantCode(), authorities);
    }

    private static String toPlatformAuthority(String roleCode) {
        try {
            return PlatformRole.valueOf(roleCode).toRoleAuthority();
        } catch (IllegalArgumentException e) {
            return "ROLE_" + roleCode.toUpperCase(Locale.ROOT);
        }
    }
}
