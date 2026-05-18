package com.toltect.hotelplatform.billing.infrastructure.persistence;

import com.toltect.hotelplatform.billing.domain.model.Invoice;
import com.toltect.hotelplatform.billing.domain.model.Payment;
import com.toltect.hotelplatform.billing.domain.model.Refund;
import com.toltect.hotelplatform.billing.domain.model.InvoiceLine;
import com.toltect.hotelplatform.billing.infrastructure.persistence.entity.InvoiceJpaEntity;
import com.toltect.hotelplatform.billing.infrastructure.persistence.entity.PaymentJpaEntity;
import com.toltect.hotelplatform.billing.infrastructure.persistence.entity.RefundJpaEntity;
import com.toltect.hotelplatform.billing.infrastructure.persistence.entity.InvoiceLineJpaEntity;

public final class BillingPersistenceMapper {
    private BillingPersistenceMapper() {
    }

    public static PaymentJpaEntity toEntity(Payment payment) {
        PaymentJpaEntity entity = new PaymentJpaEntity();
        entity.setId(payment.id());
        entity.setReservationId(payment.reservationId());
        entity.setReferencePaiement(payment.reference());
        entity.setDatePaiement(payment.paidAt());
        entity.setMontant(payment.amount());
        entity.setDevise(payment.currency());
        entity.setMethode(payment.method());
        entity.setStatut(payment.status());
        entity.setCreatedAt(payment.createdAt());
        entity.setUpdatedAt(payment.updatedAt());
        return entity;
    }

    public static Payment toDomain(PaymentJpaEntity entity) {
        return new Payment(entity.getId(), entity.getReservationId(), entity.getReferencePaiement(), entity.getDatePaiement(), entity.getMontant(), entity.getDevise(), entity.getMethode(), entity.getStatut(), entity.getCreatedAt(), entity.getUpdatedAt());
    }

    public static InvoiceJpaEntity toEntity(Invoice invoice) {
        InvoiceJpaEntity entity = new InvoiceJpaEntity();
        entity.setId(invoice.id());
        entity.setStayId(invoice.stayId());
        entity.setNumeroFacture(invoice.invoiceNumber());
        entity.setDateEmission(invoice.issuedAt());
        entity.setMontantHt(invoice.amountHt());
        entity.setMontantTva(invoice.amountTva());
        entity.setMontantTtc(invoice.amountTtc());
        entity.setDevise(invoice.currency());
        entity.setStatut(invoice.status());
        entity.setCreatedAt(invoice.createdAt());
        entity.setUpdatedAt(invoice.updatedAt());
        return entity;
    }

    public static Invoice toDomain(InvoiceJpaEntity entity) {
        return new Invoice(entity.getId(), entity.getStayId(), entity.getNumeroFacture(), entity.getDateEmission(), entity.getMontantHt(), entity.getMontantTva(), entity.getMontantTtc(), entity.getDevise(), entity.getStatut(), entity.getCreatedAt(), entity.getUpdatedAt());
    }

    public static RefundJpaEntity toEntity(Refund refund) {
        RefundJpaEntity entity = new RefundJpaEntity();
        entity.setId(refund.id());
        entity.setPaymentId(refund.paymentId());
        entity.setReference(refund.reference());
        entity.setAmount(refund.amount());
        entity.setCurrency(refund.currency());
        entity.setReason(refund.reason());
        entity.setRefundedAt(refund.refundedAt());
        entity.setCreatedAt(refund.createdAt());
        entity.setUpdatedAt(refund.updatedAt());
        return entity;
    }

    public static Refund toDomain(RefundJpaEntity entity) {
        return new Refund(entity.getId(), entity.getPaymentId(), entity.getReference(), entity.getAmount(), entity.getCurrency(), entity.getReason(), entity.getRefundedAt(), entity.getCreatedAt(), entity.getUpdatedAt());
    }


    public static InvoiceLineJpaEntity toEntity(InvoiceLine invoiceLine) {
        InvoiceLineJpaEntity entity = new InvoiceLineJpaEntity();
        entity.setId(invoiceLine.id());
        entity.setInvoiceId(invoiceLine.invoiceId());
        entity.setLineCode(invoiceLine.lineCode());
        entity.setLabel(invoiceLine.label());
        entity.setQuantity(invoiceLine.quantity());
        entity.setUnitPrice(invoiceLine.unitPrice());
        entity.setTaxRate(invoiceLine.taxRate());
        entity.setAmountHt(invoiceLine.amountHt());
        entity.setAmountTax(invoiceLine.amountTax());
        entity.setAmountTtc(invoiceLine.amountTtc());
        entity.setCreatedAt(invoiceLine.createdAt());
        entity.setUpdatedAt(invoiceLine.updatedAt());
        return entity;
    }

    public static InvoiceLine toDomain(InvoiceLineJpaEntity entity) {
        return new InvoiceLine(entity.getId(), entity.getInvoiceId(), entity.getLineCode(), entity.getLabel(), entity.getQuantity(), entity.getUnitPrice(), entity.getTaxRate(), entity.getAmountHt(), entity.getAmountTax(), entity.getAmountTtc(), entity.getCreatedAt(), entity.getUpdatedAt());
    }
}
