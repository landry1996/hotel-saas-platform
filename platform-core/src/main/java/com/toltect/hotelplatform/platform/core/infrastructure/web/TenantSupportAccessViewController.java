package com.toltect.hotelplatform.platform.core.infrastructure.web;

import com.toltect.hotelplatform.platform.core.application.dto.SupportAccessRequestDto;
import com.toltect.hotelplatform.platform.core.application.service.SupportAccessService;
import com.toltect.hotelplatform.platform.core.infrastructure.persistence.repository.TenantJpaRepository;
import com.toltect.hotelplatform.technical.multitenancy.context.TenantContextHolder;
import com.toltect.hotelplatform.technical.security.jwt.JwtPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tenant/support-access")
public class TenantSupportAccessViewController {

    private final SupportAccessService supportAccessService;
    private final TenantJpaRepository tenantJpaRepository;

    public TenantSupportAccessViewController(SupportAccessService supportAccessService,
                                             TenantJpaRepository tenantJpaRepository) {
        this.supportAccessService = supportAccessService;
        this.tenantJpaRepository = tenantJpaRepository;
    }

    @GetMapping
    public List<SupportAccessRequestDto> listRequests() {
        return supportAccessService.listByTenant(resolveTenantId());
    }

    @PostMapping("/{requestId}/approve")
    public SupportAccessRequestDto approve(@PathVariable UUID requestId,
                                           @RequestBody(required = false) ReviewNoteRequest body) {
        String note = body != null ? body.note() : null;
        return supportAccessService.approveRequest(requestId, currentUserId(), note);
    }

    @PostMapping("/{requestId}/reject")
    public SupportAccessRequestDto reject(@PathVariable UUID requestId,
                                          @RequestBody(required = false) ReviewNoteRequest body) {
        String note = body != null ? body.note() : null;
        return supportAccessService.rejectRequest(requestId, currentUserId(), note);
    }

    @PostMapping("/{requestId}/revoke")
    public SupportAccessRequestDto revoke(@PathVariable UUID requestId,
                                          @RequestBody(required = false) ReviewNoteRequest body) {
        String reason = body != null ? body.note() : "Revoked by tenant manager";
        return supportAccessService.revokeAccess(requestId, currentUserId(), reason);
    }

    private UUID resolveTenantId() {
        String code = TenantContextHolder.getTenantCode();
        return tenantJpaRepository.findByCode(code)
                .map(t -> t.getId())
                .orElseThrow(() -> new IllegalStateException("Tenant not resolved: " + code));
    }

    private UUID currentUserId() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof JwtPrincipal jwt) {
            return UUID.fromString(jwt.subject());
        }
        throw new IllegalStateException("Unable to resolve current user ID from security context");
    }

    record ReviewNoteRequest(String note) {}
}
