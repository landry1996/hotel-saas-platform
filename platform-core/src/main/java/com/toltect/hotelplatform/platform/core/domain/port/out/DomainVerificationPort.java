package com.toltect.hotelplatform.platform.core.domain.port.out;

public interface DomainVerificationPort {

    DomainVerificationResult verify(String fqdn, String verificationToken);

    record DomainVerificationResult(boolean verified, String reason) {

        public static DomainVerificationResult success() {
            return new DomainVerificationResult(true, null);
        }

        public static DomainVerificationResult failed(String reason) {
            return new DomainVerificationResult(false, reason);
        }
    }
}
