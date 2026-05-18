package com.toltect.hotelplatform.billing.domain.port.out;

import com.toltect.hotelplatform.billing.domain.model.InvoiceLine;

public interface SaveInvoiceLinePort {
    InvoiceLine save(InvoiceLine invoiceLine);
}
