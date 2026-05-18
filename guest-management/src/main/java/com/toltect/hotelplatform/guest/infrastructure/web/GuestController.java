package com.toltect.hotelplatform.guest.infrastructure.web;

import com.toltect.hotelplatform.guest.application.command.RegisterGuestCommand;
import com.toltect.hotelplatform.guest.application.command.UpdateGuestCommand;
import com.toltect.hotelplatform.guest.application.dto.GuestDto;
import com.toltect.hotelplatform.guest.domain.port.in.GuestLookupUseCase;
import com.toltect.hotelplatform.guest.domain.port.in.RegisterGuestUseCase;
import com.toltect.hotelplatform.guest.domain.port.in.UpdateGuestUseCase;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/guests")
public class GuestController {
    private final RegisterGuestUseCase registerGuestUseCase;
    private final UpdateGuestUseCase updateGuestUseCase;
    private final GuestLookupUseCase guestLookupUseCase;

    public GuestController(RegisterGuestUseCase registerGuestUseCase,
                           UpdateGuestUseCase updateGuestUseCase,
                           GuestLookupUseCase guestLookupUseCase) {
        this.registerGuestUseCase = registerGuestUseCase;
        this.updateGuestUseCase = updateGuestUseCase;
        this.guestLookupUseCase = guestLookupUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GuestDto create(@Valid @RequestBody RegisterGuestCommand command) {
        return registerGuestUseCase.register(command);
    }

    @PutMapping("/{guestId}")
    public GuestDto update(@PathVariable UUID guestId, @Valid @RequestBody UpdateGuestCommand command) {
        return updateGuestUseCase.update(guestId, command);
    }

    @GetMapping
    public List<GuestDto> list(@RequestParam(required = false) String email) {
        if (email != null && !email.isBlank()) {
            return guestLookupUseCase.findByEmail(email)
                    .map(List::of)
                    .orElse(List.of());
        }
        return guestLookupUseCase.findAll();
    }

    @GetMapping("/{guestId}")
    public GuestDto byId(@PathVariable UUID guestId) {
        return guestLookupUseCase.findById(guestId).orElseThrow(() -> new NotFoundException("Guest not found: " + guestId));
    }
}
