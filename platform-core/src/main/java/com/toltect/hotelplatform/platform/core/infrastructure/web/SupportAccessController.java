package com.toltect.hotelplatform.platform.core.infrastructure.web;

import com.toltect.hotelplatform.platform.core.application.dto.CreateSupportAccessRequestDto;
import com.toltect.hotelplatform.platform.core.application.dto.SupportAccessRequestDto;
import com.toltect.hotelplatform.platform.core.domain.port.in.SupportAccessUseCase;
import com.toltect.hotelplatform.platform.core.infrastructure.security.SupportAccessGuard;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/platform/admin/support-access")
public class SupportAccessController {

    private final SupportAccessUseCase useCase;
    private final SupportAccessGuard guard;

    public SupportAccessController(SupportAccessUseCase useCase, SupportAccessGuard guard) {
        this.useCase = useCase;
        this.guard = guard;
    }

    @PostMapping("/request")
    @PreAuthorize("hasAnyRole('PLATFORM_SUPER_ADMIN','PLATFORM_SUPPORT')")
    public ResponseEntity<SupportAccessRequestDto> requestAccess(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody CreateSupportAccessRequestDto dto,
            HttpServletRequest httpRequest) {
        UUID requesterId = UUID.fromString(principal.getUsername());
        String ipAddress = resolveClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        return ResponseEntity.ok(useCase.requestAccess(requesterId, dto, ipAddress, userAgent));
    }

    private static String resolveClientIp(HttpServletRequest req) {
        String forwarded = req.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return req.getRemoteAddr();
    }

    @PostMapping("/{requestId}/approve")
    @PreAuthorize("hasRole('PLATFORM_SUPER_ADMIN')")
    public ResponseEntity<SupportAccessRequestDto> approve(
            @PathVariable UUID requestId,
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam(required = false) String note) {
        UUID approverId = UUID.fromString(principal.getUsername());
        return ResponseEntity.ok(useCase.approveRequest(requestId, approverId, note));
    }

    @PostMapping("/{requestId}/reject")
    @PreAuthorize("hasRole('PLATFORM_SUPER_ADMIN')")
    public ResponseEntity<SupportAccessRequestDto> reject(
            @PathVariable UUID requestId,
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam(required = false) String note) {
        UUID rejectorId = UUID.fromString(principal.getUsername());
        return ResponseEntity.ok(useCase.rejectRequest(requestId, rejectorId, note));
    }

    @PostMapping("/{requestId}/revoke")
    @PreAuthorize("hasAnyRole('PLATFORM_SUPER_ADMIN','PLATFORM_SUPPORT')")
    public ResponseEntity<SupportAccessRequestDto> revoke(
            @PathVariable UUID requestId,
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam(required = false) String reason) {
        UUID revokerId = UUID.fromString(principal.getUsername());
        return ResponseEntity.ok(useCase.revokeAccess(requestId, revokerId, reason));
    }

    /** Returns the caller's active grant for a given tenant, if one exists. */
    @GetMapping("/active/{tenantId}")
    @PreAuthorize("hasAnyRole('PLATFORM_SUPER_ADMIN','PLATFORM_SUPPORT')")
    public ResponseEntity<SupportAccessRequestDto> activeGrant(
            @PathVariable UUID tenantId,
            @AuthenticationPrincipal UserDetails principal) {
        UUID agentUserId = UUID.fromString(principal.getUsername());
        return ResponseEntity.ok(useCase.findActiveAccess(agentUserId, tenantId));
    }

    /**
     * Verifies that the caller holds an active support grant for the tenant.
     * Use {@code ?mode=write} to assert write permission (DATA_RESTORE_SUPPORT scope);
     * omit or pass {@code ?mode=read} for read-only verification.
     * Returns 200 with the grant DTO on success, 401 if no active/valid grant exists.
     */
    @PostMapping("/verify/{tenantId}")
    @PreAuthorize("hasAnyRole('PLATFORM_SUPER_ADMIN','PLATFORM_SUPPORT')")
    public ResponseEntity<SupportAccessRequestDto> verifyAccess(
            @PathVariable UUID tenantId,
            @RequestParam(defaultValue = "read") String mode,
            @AuthenticationPrincipal UserDetails principal) {
        UUID agentUserId = UUID.fromString(principal.getUsername());
        if ("write".equalsIgnoreCase(mode)) {
            guard.requireWriteAccess(agentUserId, tenantId);
        } else {
            guard.requireReadOnlyAccess(agentUserId, tenantId);
        }
        return ResponseEntity.ok(useCase.findActiveAccess(agentUserId, tenantId));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('PLATFORM_SUPER_ADMIN')")
    public ResponseEntity<List<SupportAccessRequestDto>> listPending() {
        return ResponseEntity.ok(useCase.listPending());
    }

    @GetMapping("/my-requests")
    @PreAuthorize("hasAnyRole('PLATFORM_SUPER_ADMIN','PLATFORM_SUPPORT')")
    public ResponseEntity<List<SupportAccessRequestDto>> myRequests(
            @AuthenticationPrincipal UserDetails principal) {
        UUID requesterId = UUID.fromString(principal.getUsername());
        return ResponseEntity.ok(useCase.listByRequester(requesterId));
    }

    @GetMapping("/by-tenant/{tenantId}")
    @PreAuthorize("hasAnyRole('PLATFORM_SUPER_ADMIN','PLATFORM_SECURITY_AUDITOR')")
    public ResponseEntity<List<SupportAccessRequestDto>> byTenant(@PathVariable UUID tenantId) {
        return ResponseEntity.ok(useCase.listByTenant(tenantId));
    }
}
