package com.toltect.hotelplatform.platform.core.infrastructure.web;

import com.toltect.hotelplatform.platform.core.application.dto.PlatformUserProfileDto;
import com.toltect.hotelplatform.platform.core.application.dto.TenantMembershipDto;
import com.toltect.hotelplatform.platform.core.application.service.PlatformUserAccountService;
import com.toltect.hotelplatform.platform.core.application.service.PlatformUserQueryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/platform/users")
public class PlatformUserController {

    private final PlatformUserQueryService queryService;
    private final PlatformUserAccountService accountService;

    public PlatformUserController(PlatformUserQueryService queryService,
                                  PlatformUserAccountService accountService) {
        this.queryService = queryService;
        this.accountService = accountService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlatformUserProfileDto> getProfile(@PathVariable UUID id) {
        return queryService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-email")
    public ResponseEntity<PlatformUserProfileDto> getByEmail(@RequestParam String email) {
        return queryService.findByEmail(email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/memberships")
    public List<TenantMembershipDto> listMemberships(@PathVariable UUID id) {
        return queryService.listMemberships(id);
    }

    @PostMapping("/{id}/record-login")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void recordLogin(@PathVariable UUID id) {
        accountService.recordLogin(id);
    }

    @PostMapping("/{id}/verify-email")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markEmailVerified(@PathVariable UUID id) {
        accountService.markEmailVerified(id);
    }

    @PostMapping("/{id}/verify-phone")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markPhoneVerified(@PathVariable UUID id) {
        accountService.markPhoneVerified(id);
    }
}
