package com.toltect.hotelplatform.billing.application.service;

import com.toltect.hotelplatform.billing.domain.event.InvoiceIssuedEvent;
import com.toltect.hotelplatform.billing.domain.event.PaymentRegisteredEvent;
import com.toltect.hotelplatform.billing.domain.event.RefundRegisteredEvent;
import com.toltect.hotelplatform.billing.domain.model.Invoice;
import com.toltect.hotelplatform.billing.domain.model.Payment;
import com.toltect.hotelplatform.billing.domain.model.PaymentMethod;
import com.toltect.hotelplatform.billing.domain.model.PaymentStatus;
import com.toltect.hotelplatform.billing.domain.model.Refund;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
public class AccountingBillingDomainListener {
    private final AccountingPostingService accountingPostingService;

    @EventListener
    public void onInvoiceIssued(InvoiceIssuedEvent event) {
        accountingPostingService.postInvoice(new Invoice(event.invoiceId(), null, event.invoiceNumber(), OffsetDateTime.now(), event.amountHt(), event.amountTax(), event.amountTtc(), event.currency(), null, OffsetDateTime.now(), OffsetDateTime.now()));
    }

    @EventListener
    public void onPaymentRegistered(PaymentRegisteredEvent event) {
        accountingPostingService.postPayment(new Payment(event.paymentId(), event.reservationId(), event.reference(), OffsetDateTime.now(), event.amount(), event.currency(), PaymentMethod.CARD, PaymentStatus.SUCCESS, OffsetDateTime.now(), OffsetDateTime.now()));
    }

    @EventListener
    public void onRefundRegistered(RefundRegisteredEvent event) {
        accountingPostingService.postRefund(new Refund(event.refundId(), event.paymentId(), event.reference(), event.amount(), event.currency(), event.reason(), OffsetDateTime.now(), OffsetDateTime.now(), OffsetDateTime.now()));
    }
}
