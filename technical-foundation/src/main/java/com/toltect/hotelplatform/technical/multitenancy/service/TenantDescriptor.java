package com.toltect.hotelplatform.technical.multitenancy.service;

public record TenantDescriptor(String tenantCode, String schemaName, String primaryDomain, boolean active) {
}
