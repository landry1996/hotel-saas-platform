package com.toltect.hotelplatform.billing.application.service;

import com.toltect.hotelplatform.billing.application.command.RegisterPaymentCommand;
import com.toltect.hotelplatform.billing.domain.model.PaymentMethod;
import com.toltect.hotelplatform.billing.domain.port.out.LoadInvoicePort;
import com.toltect.hotelplatform.billing.domain.port.out.LoadPaymentPort;
import com.toltect.hotelplatform.billing.domain.port.out.LoadRefundPort;
import com.toltect.hotelplatform.billing.domain.port.out.SaveInvoicePort;
import com.toltect.hotelplatform.billing.domain.port.out.SavePaymentPort;
import com.toltect.hotelplatform.billing.domain.port.out.SaveRefundPort;
import com.toltect.hotelplatform.billing.domain.port.out.SaveInvoiceLinePort;
import com.toltect.hotelplatform.billing.domain.port.out.LoadAccountingEntryLinePort;
import com.toltect.hotelplatform.billing.domain.port.out.LoadAccountingJournalEntryPort;
import com.toltect.hotelplatform.billing.domain.port.out.LoadInvoiceLinePort;
import com.toltect.hotelplatform.billing.domain.port.out.LoadStayEnrichmentPort;
import com.toltect.hotelplatform.billing.domain.strategy.AccountingExportStrategy;
import com.toltect.hotelplatform.billing.domain.strategy.InvoiceNumberGenerationStrategy;
import com.toltect.hotelplatform.billing.domain.strategy.InvoiceSettlementStrategy;
import com.toltect.hotelplatform.billing.domain.strategy.PaymentReferenceGenerationStrategy;
import com.toltect.hotelplatform.billing.domain.strategy.TaxCalculationStrategy;
import com.toltect.hotelplatform.billing.infrastructure.strategy.UuidRefundReferenceGenerationStrategy;
import com.toltect.hotelplatform.booking.application.dto.ReservationDto;
import com.toltect.hotelplatform.booking.domain.model.ReservationStatus;
import com.toltect.hotelplatform.booking.domain.port.in.BookingQueryUseCase;
import com.toltect.hotelplatform.shared.kernel.domain.DomainEventPublisher;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class BillingApplicationServiceTest {

    @Test
    void shouldRegisterPaymentSuccessfully() {
        SavePaymentPort savePaymentPort = Mockito.mock(SavePaymentPort.class);
        LoadPaymentPort loadPaymentPort = Mockito.mock(LoadPaymentPort.class);
        LoadInvoicePort loadInvoicePort = Mockito.mock(LoadInvoicePort.class);
        SaveInvoicePort saveInvoicePort = Mockito.mock(SaveInvoicePort.class);
        SaveRefundPort saveRefundPort = Mockito.mock(SaveRefundPort.class);
        LoadRefundPort loadRefundPort = Mockito.mock(LoadRefundPort.class);
        SaveInvoiceLinePort saveInvoiceLinePort = Mockito.mock(SaveInvoiceLinePort.class);
        LoadInvoiceLinePort loadInvoiceLinePort = Mockito.mock(LoadInvoiceLinePort.class);
        LoadAccountingJournalEntryPort loadJournalPort = Mockito.mock(LoadAccountingJournalEntryPort.class);
        LoadAccountingEntryLinePort loadEntryLinePort = Mockito.mock(LoadAccountingEntryLinePort.class);
        LoadStayEnrichmentPort loadStayEnrichmentPort = Mockito.mock(LoadStayEnrichmentPort.class);
        BookingQueryUseCase bookingQueryUseCase = Mockito.mock(BookingQueryUseCase.class);
        PaymentReferenceGenerationStrategy paymentRef = () -> "PAY-001";
        InvoiceNumberGenerationStrategy invoiceNumber = () -> "INV-001";
        TaxCalculationStrategy tax = amountHt -> new com.toltect.hotelplatform.billing.domain.model.InvoiceTaxBreakdown(amountHt, BigDecimal.ZERO, amountHt);
        InvoiceSettlementStrategy settlement = (invoice, payments, refunds) -> invoice;
        DomainEventPublisher publisher = event -> {};
        UuidRefundReferenceGenerationStrategy refundRef = new UuidRefundReferenceGenerationStrategy();

        UUID reservationId = UUID.randomUUID();
        when(bookingQueryUseCase.findReservationById(reservationId)).thenReturn(Optional.of(new ReservationDto(reservationId, UUID.randomUUID(), UUID.randomUUID(), "RES-1", LocalDate.now(), LocalDate.now().plusDays(1), 1, 0, ReservationStatus.CONFIRMED, BigDecimal.TEN, "EUR", OffsetDateTime.now(), OffsetDateTime.now())));
        when(savePaymentPort.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        BillingApplicationService service = new BillingApplicationService(savePaymentPort, loadPaymentPort, loadInvoicePort, saveInvoicePort, saveRefundPort, loadRefundPort, saveInvoiceLinePort, loadInvoiceLinePort, loadJournalPort, loadEntryLinePort, loadStayEnrichmentPort, bookingQueryUseCase, paymentRef, invoiceNumber, refundRef, tax, settlement, List.of(), publisher);
        var dto = service.register(new RegisterPaymentCommand(reservationId, BigDecimal.TEN, "EUR", PaymentMethod.CARD));

        assertThat(dto.reference()).isEqualTo("PAY-001");
        assertThat(dto.amount()).isEqualByComparingTo("10");
    }
}
