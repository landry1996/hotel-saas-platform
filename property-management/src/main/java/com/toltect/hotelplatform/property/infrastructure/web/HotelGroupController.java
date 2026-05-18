package com.toltect.hotelplatform.property.infrastructure.web;

import com.toltect.hotelplatform.property.application.command.CreateHotelGroupCommand;
import com.toltect.hotelplatform.property.application.command.RegisterPropertyCommand;
import com.toltect.hotelplatform.property.application.command.AddOutletCommand;
import com.toltect.hotelplatform.property.application.dto.*;
import com.toltect.hotelplatform.property.domain.port.in.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController("propertyHotelGroupController")
@RequestMapping("/api/hotel-groups")
public class HotelGroupController {

    private final CreateHotelGroupUseCase createGroupUseCase;
    private final RegisterPropertyUseCase registerPropertyUseCase;
    private final AddOutletUseCase addOutletUseCase;
    private final GetGroupPortfolioUseCase getPortfolioUseCase;

    public HotelGroupController(CreateHotelGroupUseCase createGroupUseCase,
                                RegisterPropertyUseCase registerPropertyUseCase,
                                AddOutletUseCase addOutletUseCase,
                                GetGroupPortfolioUseCase getPortfolioUseCase) {
        this.createGroupUseCase = createGroupUseCase;
        this.registerPropertyUseCase = registerPropertyUseCase;
        this.addOutletUseCase = addOutletUseCase;
        this.getPortfolioUseCase = getPortfolioUseCase;
    }

    @PostMapping
    public ResponseEntity<HotelGroupDto> create(@Valid @RequestBody CreateHotelGroupCommand cmd) {
        HotelGroupDto dto = createGroupUseCase.create(cmd);
        return ResponseEntity.created(URI.create("/api/hotel-groups/" + dto.id())).body(dto);
    }

    @GetMapping
    public List<HotelGroupDto> listAll() {
        return getPortfolioUseCase.listAllGroups();
    }

    @GetMapping("/{groupId}")
    public ResponseEntity<HotelGroupDto> getById(@PathVariable UUID groupId) {
        return getPortfolioUseCase.findGroupById(groupId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-code/{code}")
    public ResponseEntity<HotelGroupDto> getByCode(@PathVariable String code) {
        return getPortfolioUseCase.findGroupByCode(code)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/properties/by-tenant/{tenantId}")
    public ResponseEntity<PropertyDto> getByTenantId(@PathVariable UUID tenantId) {
        return getPortfolioUseCase.findPropertyByTenantId(tenantId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{groupId}/portfolio")
    public GroupPortfolioDto getPortfolio(@PathVariable UUID groupId) {
        return getPortfolioUseCase.getPortfolio(groupId);
    }

    @PostMapping("/{groupId}/properties")
    public ResponseEntity<PropertyDto> registerProperty(@PathVariable UUID groupId,
                                                        @Valid @RequestBody RegisterPropertyCommand cmd) {
        RegisterPropertyCommand withGroup = new RegisterPropertyCommand(
                groupId, cmd.tenantId(), cmd.propertyCode(), cmd.name(),
                cmd.countryCode(), cmd.city(), cmd.starRating(), cmd.timezone());
        PropertyDto dto = registerPropertyUseCase.register(withGroup);
        return ResponseEntity.created(URI.create("/api/properties/" + dto.id())).body(dto);
    }

    @PostMapping("/properties/{propertyId}/outlets")
    public ResponseEntity<OutletDto> addOutlet(@PathVariable UUID propertyId,
                                               @Valid @RequestBody AddOutletCommand cmd) {
        AddOutletCommand withProp = new AddOutletCommand(propertyId, cmd.name(), cmd.type(), cmd.capacity());
        OutletDto dto = addOutletUseCase.add(withProp);
        return ResponseEntity.created(URI.create("/api/properties/" + propertyId + "/outlets/" + dto.id()))
                .body(dto);
    }
}
