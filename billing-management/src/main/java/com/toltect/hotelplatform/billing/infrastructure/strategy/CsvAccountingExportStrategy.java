package com.toltect.hotelplatform.billing.infrastructure.strategy;

import com.toltect.hotelplatform.billing.domain.model.*;
import com.toltect.hotelplatform.billing.domain.strategy.AccountingExportStrategy;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class CsvAccountingExportStrategy implements AccountingExportStrategy {
    @Override
    public boolean supports(AccountingExportFormat format) {
        return format == AccountingExportFormat.CSV;
    }

    @Override
    public AccountingExport export(LocalDate fromDate, LocalDate toDate, List<Invoice> invoices, Map<UUID, List<InvoiceLine>> invoiceLines) {
        StringBuilder csv = new StringBuilder("invoice_number,issued_at,currency,line_code,label,amount_ht,amount_tax,amount_ttc\n");
        for (Invoice invoice : invoices) {
            for (InvoiceLine line : invoiceLines.getOrDefault(invoice.id(), List.of())) {
                csv.append(invoice.invoiceNumber()).append(',')
                        .append(invoice.issuedAt()).append(',')
                        .append(invoice.currency()).append(',')
                        .append(line.lineCode()).append(',')
                        .append(sanitize(line.label())).append(',')
                        .append(line.amountHt()).append(',')
                        .append(line.amountTax()).append(',')
                        .append(line.amountTtc()).append('\n');
            }
        }
        return new AccountingExport("accounting-export-%s-%s.csv".formatted(fromDate, toDate), "text/csv", csv.toString());
    }

    private String sanitize(String value) {
        return value == null ? "" : value.replace(',', ' ');
    }
}
