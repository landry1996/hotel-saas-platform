package com.toltect.hotelplatform.billing.domain.port.in;

import com.toltect.hotelplatform.billing.application.dto.EnrichedInvoiceDto;
import com.toltect.hotelplatform.billing.application.dto.InvoiceDto;
import com.toltect.hotelplatform.billing.application.dto.PaymentDto;
import com.toltect.hotelplatform.billing.application.dto.RefundDto;
import com.toltect.hotelplatform.billing.application.dto.InvoiceLineDto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BillingQueryUseCase {
    List<PaymentDto> listPaymentsByReservation(UUID reservationId);
    Optional<InvoiceDto> findInvoiceById(UUID invoiceId);
    List<InvoiceDto> listInvoices();
    List<EnrichedInvoiceDto> listEnrichedInvoices();
    Optional<EnrichedInvoiceDto> findEnrichedInvoiceById(UUID invoiceId);
    List<RefundDto> listRefundsByPayment(UUID paymentId);
    List<InvoiceLineDto> listInvoiceLines(UUID invoiceId);
}

