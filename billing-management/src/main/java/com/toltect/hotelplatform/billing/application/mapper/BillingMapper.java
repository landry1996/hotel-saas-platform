package com.toltect.hotelplatform.billing.application.mapper;

import com.toltect.hotelplatform.billing.application.dto.AccountingEntryLineDto;
import com.toltect.hotelplatform.billing.application.dto.AccountingJournalEntryDto;
import com.toltect.hotelplatform.billing.application.dto.InvoiceDto;
import com.toltect.hotelplatform.billing.application.dto.PaymentDto;
import com.toltect.hotelplatform.billing.application.dto.RefundDto;
import com.toltect.hotelplatform.billing.application.dto.InvoiceLineDto;
import com.toltect.hotelplatform.billing.application.dto.AccountingExportDto;
import com.toltect.hotelplatform.billing.domain.model.AccountingEntryLine;
import com.toltect.hotelplatform.billing.domain.model.AccountingJournalEntry;
import com.toltect.hotelplatform.billing.domain.model.Invoice;
import com.toltect.hotelplatform.billing.domain.model.Payment;
import com.toltect.hotelplatform.billing.domain.model.Refund;
import com.toltect.hotelplatform.billing.domain.model.InvoiceLine;
import com.toltect.hotelplatform.billing.domain.model.AccountingExport;

public final class BillingMapper {
    private BillingMapper() {
    }

    public static PaymentDto toDto(Payment payment) {
        return new PaymentDto(payment.id(), payment.reservationId(), payment.reference(), payment.paidAt(), payment.amount(), payment.currency(), payment.method(), payment.status(), payment.createdAt(), payment.updatedAt());
    }

    public static InvoiceDto toDto(Invoice invoice) {
        return new InvoiceDto(invoice.id(), invoice.stayId(), invoice.invoiceNumber(), invoice.issuedAt(), invoice.amountHt(), invoice.amountTva(), invoice.amountTtc(), invoice.currency(), invoice.status(), invoice.createdAt(), invoice.updatedAt());
    }

    public static RefundDto toDto(Refund refund) {
        return new RefundDto(refund.id(), refund.paymentId(), refund.reference(), refund.amount(), refund.reason(), refund.refundedAt(), refund.createdAt(), refund.updatedAt());
    }


    public static InvoiceLineDto toDto(InvoiceLine invoiceLine) {
        return new InvoiceLineDto(invoiceLine.id(), invoiceLine.invoiceId(), invoiceLine.lineCode(), invoiceLine.label(), invoiceLine.quantity(), invoiceLine.unitPrice(), invoiceLine.taxRate(), invoiceLine.amountHt(), invoiceLine.amountTax(), invoiceLine.amountTtc(), invoiceLine.createdAt(), invoiceLine.updatedAt());
    }

    public static AccountingExportDto toDto(AccountingExport accountingExport) {
        return new AccountingExportDto(accountingExport.fileName(), accountingExport.contentType(), accountingExport.payload());
    }

    public static AccountingJournalEntryDto toDto(AccountingJournalEntry entry) {
        return new AccountingJournalEntryDto(entry.id(), entry.journalCode(), entry.reference(), entry.description(), entry.totalDebit(), entry.totalCredit(), entry.currency(), entry.postedAt());
    }

    public static AccountingEntryLineDto toDto(AccountingEntryLine line) {
        return new AccountingEntryLineDto(line.id(), line.journalEntryId(), line.accountCode(), line.entryType(), line.amount(), line.description(), line.createdAt());
    }
}
