package com.toltect.hotelplatform.billing.infrastructure.strategy;

import com.toltect.hotelplatform.billing.domain.model.Invoice;
import com.toltect.hotelplatform.billing.domain.model.InvoiceStatus;
import com.toltect.hotelplatform.billing.domain.model.Payment;
import com.toltect.hotelplatform.billing.domain.model.PaymentStatus;
import com.toltect.hotelplatform.billing.domain.model.Refund;
import com.toltect.hotelplatform.billing.domain.strategy.InvoiceSettlementStrategy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Component
public class DefaultInvoiceSettlementStrategy implements InvoiceSettlementStrategy {
    @Override
    public Invoice reconcile(Invoice invoice, List<Payment> payments, List<Refund> refunds) {
        BigDecimal paid = payments.stream()
                .filter(payment -> payment.status() == PaymentStatus.SUCCESS || payment.status() == PaymentStatus.PARTIALLY_REFUNDED || payment.status() == PaymentStatus.REFUNDED)
                .map(Payment::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal refunded = refunds.stream()
                .map(Refund::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal netPaid = paid.subtract(refunded);

        InvoiceStatus status;
        if (netPaid.compareTo(BigDecimal.ZERO) <= 0) {
            status = InvoiceStatus.ISSUED;
        } else if (netPaid.compareTo(invoice.amountTtc()) < 0) {
            status = InvoiceStatus.PARTIALLY_PAID;
        } else {
            status = InvoiceStatus.PAID;
        }

        return new Invoice(invoice.id(), invoice.stayId(), invoice.invoiceNumber(), invoice.issuedAt(), invoice.amountHt(), invoice.amountTva(), invoice.amountTtc(), invoice.currency(), status, invoice.createdAt(), OffsetDateTime.now());
    }
}
