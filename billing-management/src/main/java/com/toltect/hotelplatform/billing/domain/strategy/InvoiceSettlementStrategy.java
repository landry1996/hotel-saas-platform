package com.toltect.hotelplatform.billing.domain.strategy;

import com.toltect.hotelplatform.billing.domain.model.Invoice;
import com.toltect.hotelplatform.billing.domain.model.Payment;
import com.toltect.hotelplatform.billing.domain.model.Refund;

import java.util.List;

public interface InvoiceSettlementStrategy {
    Invoice reconcile(Invoice invoice, List<Payment> payments, List<Refund> refunds);
}
