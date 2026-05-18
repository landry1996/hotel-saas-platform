package com.toltect.hotelplatform.platform.core.infrastructure.domain;

import com.toltect.hotelplatform.platform.core.domain.port.out.DomainVerificationPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        prefix = "hotelplatform.platform.domains",
        name = "verification-mode",
        havingValue = "mock",
        matchIfMissing = true
)
public class MockDomainVerificationAdapter implements DomainVerificationPort {

    private static final Logger log = LoggerFactory.getLogger(MockDomainVerificationAdapter.class);

    @Override
    public DomainVerificationResult verify(String fqdn, String verificationToken) {
        log.info("[MOCK] Domain verification for fqdn={} token={} → SUCCESS (mock mode)", fqdn, verificationToken);
        return DomainVerificationResult.success();
    }
}
