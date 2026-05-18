package com.toltect.hotelplatform.identity.access.application.service;

import com.toltect.hotelplatform.identity.access.application.command.*;
import com.toltect.hotelplatform.identity.access.application.dto.*;
import com.toltect.hotelplatform.identity.access.domain.model.*;
import com.toltect.hotelplatform.identity.access.domain.port.in.AuthorizationUseCase;
import com.toltect.hotelplatform.identity.access.domain.port.in.EnterpriseAuthenticationUseCase;
import com.toltect.hotelplatform.identity.access.domain.port.out.*;
import com.toltect.hotelplatform.identity.access.domain.strategy.AccessPolicyStrategy;
import com.toltect.hotelplatform.identity.access.domain.strategy.RefreshTokenRotationStrategy;
import com.toltect.hotelplatform.identity.domain.model.PlatformUserAccount;
import com.toltect.hotelplatform.technical.security.jwt.JwtTokenService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class EnterpriseAuthApplicationService implements EnterpriseAuthenticationUseCase, AuthorizationUseCase {

    private final LoadPlatformUserAccountPort loadPlatformUserAccountPort;
    private final SaveRefreshTokenPort saveRefreshTokenPort;
    private final LoadRefreshTokenPort loadRefreshTokenPort;
    private final SaveMfaEnrollmentPort saveMfaEnrollmentPort;
    private final JwtTokenService jwtTokenService;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRotationStrategy refreshTokenRotationStrategy;
    private final AccessPolicyStrategy accessPolicyStrategy;
    private final TotpRfc6238Service totpRfc6238Service;
    private final TotpQrCodeService totpQrCodeService;
    private final SaveUserSessionPort saveUserSessionPort;
    private final LoadPermissionGrantPort loadPermissionGrantPort;
    private final java.util.List<com.toltect.hotelplatform.identity.access.domain.strategy.FineGrainedPermissionPolicyStrategy> fineGrainedPermissionPolicyStrategies;

    public EnterpriseAuthApplicationService(
            LoadPlatformUserAccountPort loadPlatformUserAccountPort,
            SaveRefreshTokenPort saveRefreshTokenPort,
            LoadRefreshTokenPort loadRefreshTokenPort,
            SaveMfaEnrollmentPort saveMfaEnrollmentPort,
            JwtTokenService jwtTokenService,
            PasswordEncoder passwordEncoder,
            RefreshTokenRotationStrategy refreshTokenRotationStrategy,
            AccessPolicyStrategy accessPolicyStrategy,
            TotpRfc6238Service totpRfc6238Service,
            TotpQrCodeService totpQrCodeService,
            SaveUserSessionPort saveUserSessionPort,
            LoadPermissionGrantPort loadPermissionGrantPort,
            java.util.List<com.toltect.hotelplatform.identity.access.domain.strategy.FineGrainedPermissionPolicyStrategy> fineGrainedPermissionPolicyStrategies
    ) {
        this.loadPlatformUserAccountPort = loadPlatformUserAccountPort;
        this.saveRefreshTokenPort = saveRefreshTokenPort;
        this.loadRefreshTokenPort = loadRefreshTokenPort;
        this.saveMfaEnrollmentPort = saveMfaEnrollmentPort;
        this.jwtTokenService = jwtTokenService;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenRotationStrategy = refreshTokenRotationStrategy;
        this.accessPolicyStrategy = accessPolicyStrategy;
        this.totpRfc6238Service = totpRfc6238Service;
        this.totpQrCodeService = totpQrCodeService;
        this.saveUserSessionPort = saveUserSessionPort;
        this.loadPermissionGrantPort = loadPermissionGrantPort;
        this.fineGrainedPermissionPolicyStrategies = fineGrainedPermissionPolicyStrategies;
    }

    @Override
    public AuthTokensDto login(LoginCommand command) {
        PlatformUserAccount user = loadPlatformUserAccountPort.loadByEmail(command.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (!passwordEncoder.matches(command.password(), user.passwordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        String accessToken = jwtTokenService.generateToken(user.id().toString(), user.email(), command.tenantCode(), java.util.List.of("USER"));
        String refreshToken = UUID.randomUUID() + "." + UUID.randomUUID();
        RefreshToken savedRefresh = saveRefreshTokenPort.save(new RefreshToken(
                UUID.randomUUID(), user.id(), null, hash(refreshToken), UUID.randomUUID().toString(), null,
                RefreshTokenStatus.ACTIVE, Instant.now(), Instant.now().plusSeconds(30L * 24 * 3600), null, null));
        saveUserSessionPort.save(new UserSession(UUID.randomUUID(), user.id(), null, savedRefresh.familyId(), null, null, "browser", Instant.now(), Instant.now(), Instant.now().plusSeconds(30L * 24 * 3600), false, null, null));
        return new AuthTokensDto(accessToken, refreshToken, "Bearer", 3600L);
    }

    @Override
    public AuthTokensDto refresh(RefreshAccessTokenCommand command) {
        RefreshToken current = loadRefreshTokenPort.loadByTokenHash(hash(command.refreshToken()))
                .orElseThrow(() -> new IllegalArgumentException("Refresh token invalid"));
        RefreshToken rotated = refreshTokenRotationStrategy.rotate(current, hash(UUID.randomUUID().toString()));
        saveRefreshTokenPort.save(rotated);
        String accessToken = jwtTokenService.generateToken(current.userId().toString(), "", "default", java.util.List.of("USER"));
        String refreshToken = UUID.randomUUID() + "." + UUID.randomUUID();
        return new AuthTokensDto(accessToken, refreshToken, "Bearer", 3600L);
    }

    @Override
    public void revoke(RevokeRefreshTokenCommand command) {
        loadRefreshTokenPort.loadByTokenHash(hash(command.refreshToken()))
                .ifPresent(token -> saveRefreshTokenPort.save(new RefreshToken(
                        token.id(), token.userId(), token.tenantId(), token.tokenHash(), token.familyId(), token.parentTokenId(),
                        RefreshTokenStatus.REVOKED, token.issuedAt(), token.expiresAt(), Instant.now(), command.reason())));
    }

    @Override
    public TotpEnrollmentQrDto startTotpEnrollment(StartTotpEnrollmentCommand command) {
        String secret = totpRfc6238Service.generateSecret();
        String accountName = command.email() == null ? command.userId().toString() : command.email();
        String otpauthUri = totpRfc6238Service.buildOtpAuthUri("ToltectHotelPlatform", accountName, secret);
        String qrCodeBase64Png = totpQrCodeService.toBase64Png(otpauthUri);
        MfaEnrollment enrollment = saveMfaEnrollmentPort.save(new MfaEnrollment(
                UUID.randomUUID(), command.userId(), MfaMethod.TOTP, secret, false, Instant.now(), null));
        return new TotpEnrollmentQrDto(enrollment.userId(), enrollment.secret(), otpauthUri, qrCodeBase64Png, enrollment.verified());
    }

    @Override
    public TotpEnrollmentDto confirmTotpEnrollment(ConfirmTotpEnrollmentCommand command) {
        boolean verified = totpRfc6238Service.verifyCode(command.secret(), command.code());
        MfaEnrollment enrollment = saveMfaEnrollmentPort.save(new MfaEnrollment(
                UUID.randomUUID(), command.userId(), MfaMethod.TOTP, command.secret(), verified, Instant.now(), verified ? Instant.now() : null));
        return new TotpEnrollmentDto(enrollment.userId(), enrollment.secret(), enrollment.verified(), null, null);
    }

    @Override
    public AccessDecisionDto evaluate(EvaluateAccessCommand command) {
        PermissionContext context = new PermissionContext(
                command.userId(), command.tenantId(), command.roleCodes(), command.permissions(),
                command.department(), command.owner(), command.resource(), command.action());
        AccessDecision decision = accessPolicyStrategy.evaluate(context);
        boolean fineGrained = loadPermissionGrantPort.loadActiveByTenantAndUser(command.tenantId(), command.userId()).stream().findAny().isPresent()
                && fineGrainedPermissionPolicyStrategies.stream().filter(strategy -> strategy.supports(context)).anyMatch(strategy -> strategy.isGranted(context, loadPermissionGrantPort.loadActiveByTenantAndUser(command.tenantId(), command.userId())));
        return new AccessDecisionDto(decision.granted() || fineGrained, fineGrained ? "Granted by fine-grained tenant permission" : decision.reason());
    }

    private String hash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("Cannot hash refresh token", ex);
        }
    }
}
