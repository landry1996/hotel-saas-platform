package com.toltect.hotelplatform.loyalty.infrastructure.web;

import com.toltect.hotelplatform.loyalty.application.command.EarnPointsCommand;
import com.toltect.hotelplatform.loyalty.application.command.EnrollGuestCommand;
import com.toltect.hotelplatform.loyalty.application.dto.LoyaltyAccountDto;
import com.toltect.hotelplatform.loyalty.application.dto.PointsTransactionDto;
import com.toltect.hotelplatform.loyalty.domain.port.in.EarnPointsUseCase;
import com.toltect.hotelplatform.loyalty.domain.port.in.EnrollGuestUseCase;
import com.toltect.hotelplatform.loyalty.domain.port.in.LoyaltyQueryUseCase;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/loyalty")
public class LoyaltyController {
    private final EnrollGuestUseCase enrollGuestUseCase;
    private final EarnPointsUseCase earnPointsUseCase;
    private final LoyaltyQueryUseCase loyaltyQueryUseCase;

    public LoyaltyController(EnrollGuestUseCase enrollGuestUseCase, EarnPointsUseCase earnPointsUseCase, LoyaltyQueryUseCase loyaltyQueryUseCase) {
        this.enrollGuestUseCase = enrollGuestUseCase;
        this.earnPointsUseCase = earnPointsUseCase;
        this.loyaltyQueryUseCase = loyaltyQueryUseCase;
    }

    @PostMapping("/enroll") @ResponseStatus(HttpStatus.CREATED)
    public LoyaltyAccountDto enroll(@Valid @RequestBody EnrollGuestCommand command) {
        return enrollGuestUseCase.enroll(command);
    }

    @PostMapping("/earn")
    public LoyaltyAccountDto earn(@Valid @RequestBody EarnPointsCommand command) {
        return earnPointsUseCase.earn(command);
    }

    @GetMapping("/accounts/{accountId}")
    public LoyaltyAccountDto getAccountById(@PathVariable UUID accountId) {
        return loyaltyQueryUseCase.findById(accountId)
                .orElseThrow(() -> new NotFoundException("Compte fidélité introuvable : " + accountId));
    }

    @GetMapping("/accounts/by-guest/{guestId}")
    public LoyaltyAccountDto getAccountByGuestId(@PathVariable UUID guestId) {
        return loyaltyQueryUseCase.findByGuestId(guestId)
                .orElseThrow(() -> new NotFoundException("Compte fidélité introuvable pour le client : " + guestId));
    }

    @GetMapping("/accounts/{accountId}/transactions")
    public List<PointsTransactionDto> listTransactions(@PathVariable UUID accountId) {
        return loyaltyQueryUseCase.listTransactions(accountId);
    }
}
