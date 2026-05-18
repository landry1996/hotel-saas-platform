package com.toltect.hotelplatform.billing.domain.port.out;

import com.toltect.hotelplatform.billing.domain.model.InvoiceLine;

import java.util.List;

public interface LoadInvoiceLinePort {
    List<InvoiceLine> loadByInvoiceId(java.util.UUID invoiceId);
}
