package com.toltect.hotelplatform.loyalty.infrastructure.persistence;

import com.toltect.hotelplatform.loyalty.domain.model.LoyaltyAccount;
import com.toltect.hotelplatform.loyalty.domain.model.PointsTransaction;
import com.toltect.hotelplatform.loyalty.domain.port.out.*;
import com.toltect.hotelplatform.loyalty.infrastructure.persistence.entity.LoyaltyAccountJpaEntity;
import com.toltect.hotelplatform.loyalty.infrastructure.persistence.entity.PointsTransactionJpaEntity;
import com.toltect.hotelplatform.loyalty.infrastructure.persistence.repository.LoyaltyAccountJpaRepository;
import com.toltect.hotelplatform.loyalty.infrastructure.persistence.repository.PointsTransactionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class LoyaltyJpaAdapter implements SaveLoyaltyAccountPort, LoadLoyaltyAccountPort,
        SavePointsTransactionPort, LoadPointsTransactionPort {
    private final LoyaltyAccountJpaRepository accountRepo;
    private final PointsTransactionJpaRepository txRepo;

    public LoyaltyJpaAdapter(LoyaltyAccountJpaRepository accountRepo, PointsTransactionJpaRepository txRepo) {
        this.accountRepo = accountRepo;
        this.txRepo = txRepo;
    }

    @Override public LoyaltyAccount save(LoyaltyAccount a) { return toDomain(accountRepo.save(toEntity(a))); }
    @Override public Optional<LoyaltyAccount> loadById(UUID id) { return accountRepo.findById(id).map(this::toDomain); }
    @Override public Optional<LoyaltyAccount> loadByGuestId(UUID guestId) { return accountRepo.findByGuestId(guestId).map(this::toDomain); }
    @Override public PointsTransaction save(PointsTransaction t) { return toDomain(txRepo.save(toEntity(t))); }
    @Override public List<PointsTransaction> loadByAccountId(UUID accountId) { return txRepo.findByAccountId(accountId).stream().map(this::toDomain).toList(); }

    private LoyaltyAccount toDomain(LoyaltyAccountJpaEntity e) {
        return new LoyaltyAccount(e.getId(), e.getGuestId(), e.getMemberNumber(), e.getTier(), e.getPointsBalance(), e.getCreatedAt(), e.getUpdatedAt());
    }
    private LoyaltyAccountJpaEntity toEntity(LoyaltyAccount a) {
        LoyaltyAccountJpaEntity e = new LoyaltyAccountJpaEntity();
        e.setId(a.id()); e.setGuestId(a.guestId()); e.setMemberNumber(a.memberNumber()); e.setTier(a.tier());
        e.setPointsBalance(a.pointsBalance()); e.setCreatedAt(a.createdAt()); e.setUpdatedAt(a.updatedAt());
        return e;
    }
    private PointsTransaction toDomain(PointsTransactionJpaEntity e) {
        return new PointsTransaction(e.getId(), e.getAccountId(), e.getType(), e.getPoints(), e.getReferenceId(), e.getDescription(), e.getTransactedAt(), e.getCreatedAt());
    }
    private PointsTransactionJpaEntity toEntity(PointsTransaction t) {
        PointsTransactionJpaEntity e = new PointsTransactionJpaEntity();
        e.setId(t.id()); e.setAccountId(t.accountId()); e.setType(t.type()); e.setPoints(t.points());
        e.setReferenceId(t.referenceId()); e.setDescription(t.description()); e.setTransactedAt(t.transactedAt()); e.setCreatedAt(t.createdAt());
        return e;
    }
}
