package com.toltect.hotelplatform.billing.domain.strategy;

import com.toltect.hotelplatform.billing.domain.model.AccountingExport;
import com.toltect.hotelplatform.billing.domain.model.AccountingExportFormat;
import com.toltect.hotelplatform.billing.domain.model.Invoice;
import com.toltect.hotelplatform.billing.domain.model.InvoiceLine;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface AccountingExportStrategy {
    boolean supports(AccountingExportFormat format);
    AccountingExport export(LocalDate fromDate, LocalDate toDate, List<Invoice> invoices, Map<UUID, List<InvoiceLine>> invoiceLines);
}
