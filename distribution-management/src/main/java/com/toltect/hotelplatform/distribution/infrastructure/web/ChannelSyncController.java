package com.toltect.hotelplatform.distribution.infrastructure.web;

import com.toltect.hotelplatform.distribution.application.command.TriggerInventorySyncCommand;
import com.toltect.hotelplatform.distribution.application.command.TriggerRateSyncCommand;
import com.toltect.hotelplatform.distribution.application.dto.CommissionEntryDto;
import com.toltect.hotelplatform.distribution.application.dto.ExternalReservationDto;
import com.toltect.hotelplatform.distribution.application.dto.RateParityAlertDto;
import com.toltect.hotelplatform.distribution.application.dto.SyncResultDto;
import com.toltect.hotelplatform.distribution.domain.port.in.CommissionTrackingUseCase;
import com.toltect.hotelplatform.distribution.domain.port.in.ImportExternalReservationUseCase;
import com.toltect.hotelplatform.distribution.domain.port.in.InventorySyncUseCase;
import com.toltect.hotelplatform.distribution.domain.port.in.RateParityCheckUseCase;
import com.toltect.hotelplatform.distribution.domain.port.in.RateSyncUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/distribution/channels/{channelId}")
@RequiredArgsConstructor
public class ChannelSyncController {

    private final InventorySyncUseCase inventorySyncUseCase;
    private final RateSyncUseCase rateSyncUseCase;
    private final ImportExternalReservationUseCase importReservationUseCase;
    private final CommissionTrackingUseCase commissionTrackingUseCase;
    private final RateParityCheckUseCase rateParityCheckUseCase;

    // --- Inventory sync ---

    @PostMapping("/sync/inventory")
    public SyncResultDto syncInventory(@PathVariable UUID channelId,
                                       @Valid @RequestBody TriggerInventorySyncCommand command) {
        return inventorySyncUseCase.syncInventory(
                new TriggerInventorySyncCommand(channelId, command.from(), command.to()));
    }

    // --- Rate sync ---

    @PostMapping("/sync/rates")
    public SyncResultDto syncRates(@PathVariable UUID channelId,
                                   @Valid @RequestBody TriggerRateSyncCommand command) {
        return rateSyncUseCase.syncRates(
                new TriggerRateSyncCommand(channelId, command.roomTypeId(),
                        command.from(), command.to(), command.currency()));
    }

    // --- Reservation import ---

    @PostMapping("/reservations/import")
    @ResponseStatus(HttpStatus.CREATED)
    public List<ExternalReservationDto> importReservations(@PathVariable UUID channelId) {
        return importReservationUseCase.importReservations(channelId);
    }

    @GetMapping("/reservations")
    public List<ExternalReservationDto> listReservations(@PathVariable UUID channelId) {
        return importReservationUseCase.listImported(channelId);
    }

    // --- Commission tracking ---

    @PostMapping("/commissions")
    @ResponseStatus(HttpStatus.CREATED)
    public CommissionEntryDto trackCommission(@PathVariable UUID channelId,
                                              @RequestParam String externalRef,
                                              @RequestParam BigDecimal baseAmount,
                                              @RequestParam String currency) {
        return commissionTrackingUseCase.trackCommission(channelId, externalRef, baseAmount, currency);
    }

    @GetMapping("/commissions")
    public List<CommissionEntryDto> listCommissions(@PathVariable UUID channelId) {
        return commissionTrackingUseCase.listByChannel(channelId);
    }

    // --- Rate parity ---

    @PostMapping("/parity-check")
    public List<RateParityAlertDto> checkParity(@PathVariable UUID channelId,
                                                @RequestParam UUID roomTypeId,
                                                @RequestParam LocalDate from,
                                                @RequestParam LocalDate to,
                                                @RequestParam String currency) {
        return rateParityCheckUseCase.checkParity(channelId, roomTypeId, from, to, currency);
    }

    @GetMapping("/parity-alerts")
    public List<RateParityAlertDto> listParityAlerts(@PathVariable UUID channelId) {
        return rateParityCheckUseCase.listAlerts(channelId);
    }
}
