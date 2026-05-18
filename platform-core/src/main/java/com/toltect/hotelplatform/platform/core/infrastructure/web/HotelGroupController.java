package com.toltect.hotelplatform.platform.core.infrastructure.web;

import com.toltect.hotelplatform.platform.core.application.dto.CreateHotelGroupRequest;
import com.toltect.hotelplatform.platform.core.application.dto.HotelGroupDto;
import com.toltect.hotelplatform.platform.core.application.service.HotelGroupService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("platformAdminHotelGroupController")
@RequestMapping("/api/platform/admin/hotel-groups")
public class HotelGroupController {

    private final HotelGroupService service;

    public HotelGroupController(HotelGroupService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PLATFORM_SUPER_ADMIN','PLATFORM_BILLING_ADMIN','PLATFORM_SECURITY_AUDITOR')")
    public ResponseEntity<List<HotelGroupDto>> listAll() {
        return ResponseEntity.ok(service.listAll());
    }

    @GetMapping("/{code}")
    @PreAuthorize("hasAnyRole('PLATFORM_SUPER_ADMIN','PLATFORM_BILLING_ADMIN','PLATFORM_SECURITY_AUDITOR')")
    public ResponseEntity<HotelGroupDto> getByCode(@PathVariable String code) {
        return ResponseEntity.ok(service.getByCode(code));
    }

    @PostMapping
    @PreAuthorize("hasRole('PLATFORM_SUPER_ADMIN')")
    public ResponseEntity<HotelGroupDto> register(@Valid @RequestBody CreateHotelGroupRequest request) {
        return ResponseEntity.ok(service.register(request));
    }
}
