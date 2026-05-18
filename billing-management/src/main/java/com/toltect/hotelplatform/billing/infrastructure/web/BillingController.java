package com.toltect.hotelplatform.billing.infrastructure.web;

import com.toltect.hotelplatform.billing.application.command.*;
import com.toltect.hotelplatform.billing.application.dto.*;
import com.toltect.hotelplatform.billing.domain.model.PaymentMethod;
import com.toltect.hotelplatform.billing.domain.port.in.*;
import com.toltect.hotelplatform.billing.infrastructure.persistence.repository.InvoiceJpaRepository;
import com.toltect.hotelplatform.booking.infrastructure.persistence.repository.SejourJpaRepository;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/billing")
@RequiredArgsConstructor
public class BillingController {
    private final RegisterPaymentUseCase registerPaymentUseCase;
    private final IssueInvoiceUseCase issueInvoiceUseCase;
    private final RefundPaymentUseCase refundPaymentUseCase;
    private final BillingQueryUseCase billingQueryUseCase;
    private final AddInvoiceLineUseCase addInvoiceLineUseCase;
    private final ExportAccountingUseCase exportAccountingUseCase;
    private final AccountingLedgerQueryUseCase accountingLedgerQueryUseCase;
    private final SejourJpaRepository sejourJpaRepository;
    private final InvoiceJpaRepository invoiceJpaRepository;


    @PostMapping("/payments") @ResponseStatus(HttpStatus.CREATED)
    public PaymentDto registerPayment(@Valid @RequestBody RegisterPaymentCommand command) {
        return registerPaymentUseCase.register(command);
    }

    @PostMapping("/invoices") @ResponseStatus(HttpStatus.CREATED)
    public InvoiceDto issueInvoice(@Valid @RequestBody IssueInvoiceCommand command) {
        return issueInvoiceUseCase.issue(command);
    }

    @PostMapping("/refunds") @ResponseStatus(HttpStatus.CREATED)
    public RefundDto refundPayment(@Valid @RequestBody RefundPaymentCommand command) {
        return refundPaymentUseCase.refund(command);
    }

    @PostMapping("/invoice-lines") @ResponseStatus(HttpStatus.CREATED)
    public InvoiceLineDto addInvoiceLine(@Valid @RequestBody AddInvoiceLineCommand command) {
        return addInvoiceLineUseCase.addLine(command);
    }

    @PostMapping("/exports/accounting")
    public AccountingExportDto exportAccounting(@Valid @RequestBody ExportAccountingCommand command) {
        return exportAccountingUseCase.export(command);
    }

    @GetMapping("/reservations/{reservationId}/payments")
    public List<PaymentDto> listPayments(@PathVariable UUID reservationId) {
        return billingQueryUseCase.listPaymentsByReservation(reservationId);
    }

    @GetMapping("/payments/{paymentId}/refunds")
    public List<RefundDto> listRefunds(@PathVariable UUID paymentId) {
        return billingQueryUseCase.listRefundsByPayment(paymentId);
    }

    @GetMapping("/invoices")
    public List<EnrichedInvoiceDto> listInvoices() {
        return billingQueryUseCase.listEnrichedInvoices();
    }

    @GetMapping("/invoices/{invoiceId}")
    public EnrichedInvoiceDto getInvoice(@PathVariable UUID invoiceId) {
        return billingQueryUseCase.findEnrichedInvoiceById(invoiceId)
                .orElseThrow(() -> new NotFoundException("Facture introuvable."));
    }

    @GetMapping("/invoices/{invoiceId}/lines")
    public List<InvoiceLineDto> listInvoiceLines(@PathVariable UUID invoiceId) {
        return billingQueryUseCase.listInvoiceLines(invoiceId);
    }

    @GetMapping("/journal")
    public List<AccountingJournalEntryDto> listJournalEntries() {
        return accountingLedgerQueryUseCase.listJournalEntries();
    }

    @GetMapping("/journal/{journalEntryId}/lines")
    public List<AccountingEntryLineDto> listJournalEntryLines(@PathVariable UUID journalEntryId) {
        return accountingLedgerQueryUseCase.listJournalEntryLines(journalEntryId);
    }

    @PostMapping("/invoices/by-reservation") @ResponseStatus(HttpStatus.CREATED)
    public InvoiceDto issueInvoiceByReservation(@Valid @RequestBody IssueByReservationRequest request) {
        UUID stayId = sejourJpaRepository.findByReservation_Id(request.reservationId())
                .map(s -> s.getId())
                .orElseThrow(() -> new NotFoundException("Séjour introuvable pour la réservation : " + request.reservationId()));
        return issueInvoiceUseCase.issue(new IssueInvoiceCommand(stayId, request.amountHt(), request.currency()));
    }

    @PostMapping("/payments/by-invoice") @ResponseStatus(HttpStatus.CREATED)
    public PaymentDto registerPaymentByInvoice(@Valid @RequestBody PayByInvoiceRequest request) {
        UUID stayId = invoiceJpaRepository.findById(request.invoiceId())
                .map(i -> i.getStayId())
                .orElseThrow(() -> new NotFoundException("Facture introuvable : " + request.invoiceId()));
        UUID reservationId = sejourJpaRepository.findReservationIdByStayId(stayId)
                .orElseThrow(() -> new NotFoundException("Séjour introuvable pour stayId : " + stayId));
        return registerPaymentUseCase.register(new RegisterPaymentCommand(reservationId, request.amount(), request.currency(), request.method()));
    }

    record IssueByReservationRequest(
            @NotNull UUID reservationId,
            @NotNull @DecimalMin("0.00") BigDecimal amountHt,
            @NotBlank String currency) {}

    record PayByInvoiceRequest(
            @NotNull UUID invoiceId,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            @NotBlank String currency,
            @NotNull PaymentMethod method) {}
}
