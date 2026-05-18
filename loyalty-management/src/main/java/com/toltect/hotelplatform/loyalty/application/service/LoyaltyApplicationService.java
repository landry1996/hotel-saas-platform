package com.toltect.hotelplatform.loyalty.application.service;

import com.toltect.hotelplatform.loyalty.application.command.EarnPointsCommand;
import com.toltect.hotelplatform.loyalty.application.command.EnrollGuestCommand;
import com.toltect.hotelplatform.loyalty.application.dto.LoyaltyAccountDto;
import com.toltect.hotelplatform.loyalty.application.dto.PointsTransactionDto;
import com.toltect.hotelplatform.loyalty.domain.model.*;
import com.toltect.hotelplatform.loyalty.domain.port.in.EarnPointsUseCase;
import com.toltect.hotelplatform.loyalty.domain.port.in.EnrollGuestUseCase;
import com.toltect.hotelplatform.loyalty.domain.port.in.LoyaltyQueryUseCase;
import com.toltect.hotelplatform.loyalty.domain.port.out.*;
import com.toltect.hotelplatform.shared.kernel.exception.BusinessException;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class LoyaltyApplicationService implements EnrollGuestUseCase, EarnPointsUseCase, LoyaltyQueryUseCase {
    private final SaveLoyaltyAccountPort saveAccountPort;
    private final LoadLoyaltyAccountPort loadAccountPort;
    private final SavePointsTransactionPort saveTransactionPort;
    private final LoadPointsTransactionPort loadTransactionPort;

    public LoyaltyApplicationService(SaveLoyaltyAccountPort saveAccountPort,
                                     LoadLoyaltyAccountPort loadAccountPort,
                                     SavePointsTransactionPort saveTransactionPort,
                                     LoadPointsTransactionPort loadTransactionPort) {
        this.saveAccountPort = saveAccountPort;
        this.loadAccountPort = loadAccountPort;
        this.saveTransactionPort = saveTransactionPort;
        this.loadTransactionPort = loadTransactionPort;
    }

    @Override
    public LoyaltyAccountDto enroll(EnrollGuestCommand command) {
        if (loadAccountPort.loadByGuestId(command.guestId()).isPresent()) {
            throw new BusinessException("Le client est déjà inscrit au programme de fidélité.");
        }
        OffsetDateTime now = OffsetDateTime.now();
        String memberNumber = "LYL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        LoyaltyAccount account = new LoyaltyAccount(UUID.randomUUID(), command.guestId(),
                memberNumber, LoyaltyTier.STANDARD, 0, now, now);
        return toDto(saveAccountPort.save(account));
    }

    @Override
    public LoyaltyAccountDto earn(EarnPointsCommand command) {
        LoyaltyAccount account = loadAccountPort.loadByGuestId(command.guestId())
                .orElseThrow(() -> new NotFoundException("Compte fidélité introuvable pour le client : " + command.guestId()));
        int newBalance = account.pointsBalance() + command.points();
        LoyaltyTier newTier = computeTier(newBalance);
        OffsetDateTime now = OffsetDateTime.now();
        LoyaltyAccount updated = new LoyaltyAccount(account.id(), account.guestId(), account.memberNumber(),
                newTier, newBalance, account.createdAt(), now);
        saveTransactionPort.save(new PointsTransaction(UUID.randomUUID(), account.id(),
                PointsTransactionType.EARN, command.points(), command.referenceId(),
                command.description(), now, now));
        return toDto(saveAccountPort.save(updated));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LoyaltyAccountDto> findById(UUID accountId) {
        return loadAccountPort.loadById(accountId).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LoyaltyAccountDto> findByGuestId(UUID guestId) {
        return loadAccountPort.loadByGuestId(guestId).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PointsTransactionDto> listTransactions(UUID accountId) {
        return loadTransactionPort.loadByAccountId(accountId).stream().map(this::toTxDto).toList();
    }

    private LoyaltyTier computeTier(int points) {
        if (points >= 10000) return LoyaltyTier.PLATINUM;
        if (points >= 5000) return LoyaltyTier.GOLD;
        if (points >= 1000) return LoyaltyTier.SILVER;
        return LoyaltyTier.STANDARD;
    }

    private LoyaltyAccountDto toDto(LoyaltyAccount a) {
        return new LoyaltyAccountDto(a.id(), a.guestId(), a.memberNumber(), a.tier(), a.pointsBalance(), a.createdAt(), a.updatedAt());
    }

    private PointsTransactionDto toTxDto(PointsTransaction t) {
        return new PointsTransactionDto(t.id(), t.accountId(), t.type(), t.points(), t.referenceId(), t.description(), t.transactedAt());
    }
}
