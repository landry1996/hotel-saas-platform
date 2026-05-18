package com.toltect.hotelplatform.finance.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record GeneralLedgerAccount(
        UUID id,
        String code,
        String name,
        LedgerAccountType type,
        boolean reconcilable,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
