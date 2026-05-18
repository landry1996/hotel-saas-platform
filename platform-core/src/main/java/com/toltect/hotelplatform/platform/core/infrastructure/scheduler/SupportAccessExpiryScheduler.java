package com.toltect.hotelplatform.platform.core.infrastructure.scheduler;

import com.toltect.hotelplatform.platform.core.domain.model.SupportAccessRequest;
import com.toltect.hotelplatform.platform.core.domain.model.SupportAccessStatus;
import com.toltect.hotelplatform.platform.core.domain.port.out.LoadSupportAccessRequestPort;
import com.toltect.hotelplatform.platform.core.domain.port.out.SaveSupportAccessRequestPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Periodically marks APPROVED support-access grants that have passed their
 * expiresAt timestamp as EXPIRED, using SupportAccessRequest.isExpired().
 */
@Component
public class SupportAccessExpiryScheduler {

    private static final Logger log = LoggerFactory.getLogger(SupportAccessExpiryScheduler.class);

    private final LoadSupportAccessRequestPort loadPort;
    private final SaveSupportAccessRequestPort savePort;

    public SupportAccessExpiryScheduler(LoadSupportAccessRequestPort loadPort,
                                        SaveSupportAccessRequestPort savePort) {
        this.loadPort = loadPort;
        this.savePort = savePort;
    }

    @Scheduled(fixedDelayString = "${platform.support-access.expiry-check-ms:900000}")
    @Transactional
    public void expireStaleGrants() {
        List<SupportAccessRequest> approved = loadPort.findByStatus(SupportAccessStatus.APPROVED);
        List<SupportAccessRequest> toExpire = approved.stream()
                .filter(SupportAccessRequest::isExpired)
                .toList();

        if (toExpire.isEmpty()) return;

        log.info("Expiring {} stale support-access grant(s)", toExpire.size());
        toExpire.forEach(r -> {
            SupportAccessRequest expired = new SupportAccessRequest(
                    r.id(), r.requesterUserId(), r.tenantId(),
                    r.scope(), r.justification(),
                    SupportAccessStatus.EXPIRED,
                    r.readOnly(), r.sensitiveDataAllowed(),
                    r.approvedByUserId(), null,
                    r.expiresAt(), null, null, null,
                    r.createdAt(), Instant.now()
            );
            savePort.save(expired);
            log.debug("Expired support-access grant {} for tenant {}", r.id(), r.tenantId());
        });
    }
}
