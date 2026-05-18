package com.toltect.hotelplatform.platform.core.domain.model;

public enum SupportAccessScope {

    TECHNICAL_DIAGNOSTIC(true, false),
    BOOKING_SUPPORT_READONLY(true, false),
    BILLING_SUPPORT_READONLY(true, false),
    INTEGRATION_SUPPORT(true, false),
    DATA_RESTORE_SUPPORT(false, false);

    private final boolean readOnly;
    private final boolean sensitiveDataAllowed;

    SupportAccessScope(boolean readOnly, boolean sensitiveDataAllowed) {
        this.readOnly = readOnly;
        this.sensitiveDataAllowed = sensitiveDataAllowed;
    }

    public boolean isReadOnly() { return readOnly; }
    public boolean isSensitiveDataAllowed() { return sensitiveDataAllowed; }
}
