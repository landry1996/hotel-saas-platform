package com.toltect.hotelplatform.billing.domain.port.out;

import com.toltect.hotelplatform.billing.domain.model.Invoice;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadInvoicePort {
    Optional<Invoice> loadById(UUID invoiceId);
    Optional<Invoice> loadByStayId(UUID stayId);
    List<Invoice> loadAll();
}
