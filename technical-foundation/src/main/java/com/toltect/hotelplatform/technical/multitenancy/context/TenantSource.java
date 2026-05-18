package com.toltect.hotelplatform.technical.multitenancy.context;

public enum TenantSource {
    DOMAIN,
    HEADER,
    JWT,
    DEFAULT
}
