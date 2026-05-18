package com.toltect.hotelplatform.tenant.provisioning.application.strategy;

import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class DefaultSchemaNameStrategy implements SchemaNameStrategy {

    @Override
    public String buildSchemaName(String tenantCode) {
        return "htl_" + tenantCode.toLowerCase(Locale.ROOT).replace('-', '_');
    }
}
