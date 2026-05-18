package com.toltect.hotelplatform.billing.domain.port.out;

import com.toltect.hotelplatform.billing.domain.model.Invoice;

public interface SaveInvoicePort {
    Invoice save(Invoice invoice);
}
