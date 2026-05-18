package com.toltect.hotelplatform.staff.infrastructure.web;

import com.toltect.hotelplatform.staff.application.command.RegisterStaffCommand;
import com.toltect.hotelplatform.staff.application.dto.StaffMemberDto;
import com.toltect.hotelplatform.staff.domain.model.StaffRole;
import com.toltect.hotelplatform.staff.domain.model.StaffStatus;
import com.toltect.hotelplatform.staff.domain.port.in.RegisterStaffUseCase;
import com.toltect.hotelplatform.staff.domain.port.in.StaffQueryUseCase;
import com.toltect.hotelplatform.staff.domain.port.in.UpdateStaffStatusUseCase;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/staff")
public class StaffController {
    private final RegisterStaffUseCase registerStaffUseCase;
    private final UpdateStaffStatusUseCase updateStaffStatusUseCase;
    private final StaffQueryUseCase staffQueryUseCase;

    public StaffController(RegisterStaffUseCase registerStaffUseCase,
                           UpdateStaffStatusUseCase updateStaffStatusUseCase,
                           StaffQueryUseCase staffQueryUseCase) {
        this.registerStaffUseCase = registerStaffUseCase;
        this.updateStaffStatusUseCase = updateStaffStatusUseCase;
        this.staffQueryUseCase = staffQueryUseCase;
    }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public StaffMemberDto register(@Valid @RequestBody RegisterStaffCommand command) {
        return registerStaffUseCase.register(command);
    }

    @GetMapping
    public List<StaffMemberDto> list(@RequestParam(required = false) StaffRole role) {
        return role != null ? staffQueryUseCase.findByRole(role) : staffQueryUseCase.findAll();
    }

    @GetMapping("/{id}")
    public StaffMemberDto getById(@PathVariable UUID id) {
        return staffQueryUseCase.findById(id).orElseThrow(() -> new NotFoundException("Membre introuvable : " + id));
    }

    @PatchMapping("/{id}/status")
    public StaffMemberDto updateStatus(@PathVariable UUID id, @RequestParam StaffStatus status) {
        return updateStaffStatusUseCase.updateStatus(id, status);
    }
}
