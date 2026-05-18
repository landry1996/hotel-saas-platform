package com.toltect.hotelplatform.billing.infrastructure.strategy;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.toltect.hotelplatform.billing.domain.model.*;
import com.toltect.hotelplatform.billing.domain.strategy.AccountingExportStrategy;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class JsonAccountingExportStrategy implements AccountingExportStrategy {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean supports(AccountingExportFormat format) {
        return format == AccountingExportFormat.JSON;
    }

    @Override
    public AccountingExport export(LocalDate fromDate, LocalDate toDate, List<Invoice> invoices, Map<UUID, List<InvoiceLine>> invoiceLines) {
        try {
            String payload = objectMapper.writeValueAsString(Map.of(
                    "fromDate", fromDate,
                    "toDate", toDate,
                    "invoices", invoices,
                    "invoiceLines", invoiceLines
            ));
            return new AccountingExport("accounting-export-%s-%s.json".formatted(fromDate, toDate), "application/json", payload);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to serialize accounting export.", exception);
        }
    }
}
