package com.toltect.hotelplatform.finance.domain.model;

import java.time.Instant;
import java.util.UUID;

public record AccountingPeriodCloseApprovalBridge(
        UUID id,
        UUID closeJobId,
        UUID approvalRequestId,
        Instant createdAt,
        Long version
) {}
