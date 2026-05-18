package com.toltect.hotelplatform.tenant.provisioning.application.strategy;

public interface SchemaNameStrategy {

    String buildSchemaName(String tenantCode);
}
