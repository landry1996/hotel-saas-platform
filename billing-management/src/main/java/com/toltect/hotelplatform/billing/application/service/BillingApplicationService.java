package com.toltect.hotelplatform.billing.application.service;

import com.toltect.hotelplatform.billing.application.command.*;
import com.toltect.hotelplatform.billing.application.dto.*;
import com.toltect.hotelplatform.billing.application.mapper.BillingMapper;
import com.toltect.hotelplatform.billing.domain.port.out.LoadAccountingEntryLinePort;
import com.toltect.hotelplatform.billing.domain.port.out.LoadStayEnrichmentPort;
import com.toltect.hotelplatform.billing.domain.event.InvoiceIssuedEvent;
import com.toltect.hotelplatform.billing.domain.event.PaymentRegisteredEvent;
import com.toltect.hotelplatform.billing.domain.event.RefundRegisteredEvent;
import com.toltect.hotelplatform.billing.domain.model.*;
import com.toltect.hotelplatform.billing.domain.port.in.*;
import com.toltect.hotelplatform.billing.domain.port.out.*;
import com.toltect.hotelplatform.billing.domain.strategy.*;
import com.toltect.hotelplatform.billing.infrastructure.strategy.UuidRefundReferenceGenerationStrategy;
import com.toltect.hotelplatform.booking.domain.port.in.BookingQueryUseCase;
import com.toltect.hotelplatform.shared.kernel.domain.DomainEventPublisher;
import com.toltect.hotelplatform.shared.kernel.exception.BusinessException;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import com.toltect.hotelplatform.shared.kernel.ids.UuidGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.*;

@Service
@Transactional
@RequiredArgsConstructor
public class BillingApplicationService implements RegisterPaymentUseCase, IssueInvoiceUseCase, RefundPaymentUseCase, BillingQueryUseCase, AddInvoiceLineUseCase, ExportAccountingUseCase, AccountingLedgerQueryUseCase {

    private final SavePaymentPort savePaymentPort;
    private final LoadPaymentPort loadPaymentPort;
    private final LoadInvoicePort loadInvoicePort;
    private final SaveInvoicePort saveInvoicePort;
    private final SaveRefundPort saveRefundPort;
    private final LoadRefundPort loadRefundPort;
    private final SaveInvoiceLinePort saveInvoiceLinePort;
    private final LoadInvoiceLinePort loadInvoiceLinePort;
    private final LoadAccountingJournalEntryPort loadAccountingJournalEntryPort;
    private final LoadAccountingEntryLinePort loadAccountingEntryLinePort;
    private final LoadStayEnrichmentPort loadStayEnrichmentPort;
    private final BookingQueryUseCase bookingQueryUseCase;
    private final PaymentReferenceGenerationStrategy paymentReferenceGenerationStrategy;
    private final InvoiceNumberGenerationStrategy invoiceNumberGenerationStrategy;
    private final UuidRefundReferenceGenerationStrategy refundReferenceGenerationStrategy;
    private final TaxCalculationStrategy taxCalculationStrategy;
    private final InvoiceSettlementStrategy invoiceSettlementStrategy;
    private final List<AccountingExportStrategy> accountingExportStrategies;
    private final DomainEventPublisher domainEventPublisher;

    @Override
    public PaymentDto register(RegisterPaymentCommand command) {
        bookingQueryUseCase.findReservationById(command.reservationId())
                .orElseThrow(() -> new NotFoundException("Réservation introuvable pour le paiement."));
        OffsetDateTime now = OffsetDateTime.now();
        Payment payment = new Payment(UuidGenerator.newUuid(), command.reservationId(), paymentReferenceGenerationStrategy.nextReference(), now, command.amount(), command.currency(), command.method(), PaymentStatus.SUCCESS, now, now);
        Payment saved = savePaymentPort.save(payment);
        domainEventPublisher.publish(new PaymentRegisteredEvent(saved.id(), saved.reservationId(), saved.reference(), saved.amount(), saved.currency(), saved.status(), Instant.now()));
        return BillingMapper.toDto(saved);
    }

    @Override
    public InvoiceDto issue(IssueInvoiceCommand command) {
        InvoiceTaxBreakdown taxBreakdown = taxCalculationStrategy.calculate(command.amountHt());
        OffsetDateTime now = OffsetDateTime.now();
        Invoice invoice = new Invoice(UuidGenerator.newUuid(), command.stayId(), invoiceNumberGenerationStrategy.nextInvoiceNumber(), now, taxBreakdown.amountHt(), taxBreakdown.taxAmount(), taxBreakdown.amountTtc(), command.currency(), InvoiceStatus.ISSUED, now, now);
        Invoice saved = saveInvoicePort.save(invoice);
        domainEventPublisher.publish(new InvoiceIssuedEvent(saved.id(), saved.stayId(), saved.invoiceNumber(), saved.amountHt(), saved.amountTva(), saved.amountTtc(), saved.currency(), Instant.now()));
        return BillingMapper.toDto(saved);
    }

    @Override
    public RefundDto refund(RefundPaymentCommand command) {
        Payment payment = loadPaymentPort.loadById(command.paymentId()).orElseThrow(() -> new NotFoundException("Paiement introuvable pour remboursement."));
        List<Refund> existingRefunds = loadRefundPort.loadByPaymentId(command.paymentId());
        BigDecimal alreadyRefunded = existingRefunds.stream().map(Refund::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal refundable = payment.amount().subtract(alreadyRefunded);
        if (command.amount().compareTo(refundable) > 0) {
            throw new BusinessException("Le montant demandé dépasse le solde remboursable du paiement.");
        }
        OffsetDateTime now = OffsetDateTime.now();
        Refund refund = new Refund(UuidGenerator.newUuid(), payment.id(), refundReferenceGenerationStrategy.nextReference(), command.amount(), payment.currency(), command.reason(), now, now, now);
        Refund savedRefund = saveRefundPort.save(refund);
        PaymentStatus paymentStatus = command.amount().compareTo(refundable) == 0 ? PaymentStatus.REFUNDED : PaymentStatus.PARTIALLY_REFUNDED;
        savePaymentPort.save(new Payment(payment.id(), payment.reservationId(), payment.reference(), payment.paidAt(), payment.amount(), payment.currency(), payment.method(), paymentStatus, payment.createdAt(), OffsetDateTime.now()));
        domainEventPublisher.publish(new RefundRegisteredEvent(savedRefund.id(), savedRefund.paymentId(), savedRefund.reference(), savedRefund.amount(), savedRefund.currency(), savedRefund.reason(), Instant.now()));
        return BillingMapper.toDto(savedRefund);
    }

    @Override
    public InvoiceLineDto addLine(AddInvoiceLineCommand command) {
        Invoice invoice = loadInvoicePort.loadById(command.invoiceId()).orElseThrow(() -> new NotFoundException("Facture introuvable."));
        OffsetDateTime now = OffsetDateTime.now();
        BigDecimal amountHt = command.unitPrice().multiply(command.quantity());
        BigDecimal amountTax = amountHt.multiply(command.taxRate());
        BigDecimal amountTtc = amountHt.add(amountTax);
        InvoiceLine line = new InvoiceLine(UuidGenerator.newUuid(), command.invoiceId(), command.lineCode(), command.label(), command.quantity(), command.unitPrice(), command.taxRate(), amountHt, amountTax, amountTtc, now, now);
        InvoiceLine saved = saveInvoiceLinePort.save(line);

        BigDecimal newAmountHt = invoice.amountHt().add(amountHt);
        BigDecimal newAmountTva = invoice.amountTva().add(amountTax);
        BigDecimal newAmountTtc = invoice.amountTtc().add(amountTtc);
        Invoice updatedInvoice = new Invoice(invoice.id(), invoice.stayId(), invoice.invoiceNumber(), invoice.issuedAt(), newAmountHt, newAmountTva, newAmountTtc, invoice.currency(), invoice.status(), invoice.createdAt(), OffsetDateTime.now());
        List<Payment> payments = loadPaymentPort.loadByReservationId(invoice.stayId());
        List<Refund> refunds = payments.stream().flatMap(p -> loadRefundPort.loadByPaymentId(p.id()).stream()).toList();
        Invoice reconciled = invoiceSettlementStrategy.reconcile(updatedInvoice, payments, refunds);
        saveInvoicePort.save(reconciled);
        return BillingMapper.toDto(saved);
    }

    @Override
    public AccountingExportDto export(ExportAccountingCommand command) {
        List<Invoice> invoices = loadInvoicePort.loadAll().stream()
                .filter(invoice -> !invoice.issuedAt().toLocalDate().isBefore(command.fromDate()) && !invoice.issuedAt().toLocalDate().isAfter(command.toDate()))
                .toList();
        Map<UUID, List<InvoiceLine>> invoiceLines = new HashMap<>();
        invoices.forEach(invoice -> invoiceLines.put(invoice.id(), loadInvoiceLinePort.loadByInvoiceId(invoice.id())));
        AccountingExport accountingExport = accountingExportStrategies.stream()
                .filter(strategy -> strategy.supports(command.format()))
                .findFirst()
                .orElseThrow(() -> new BusinessException("Aucune stratégie d'export disponible pour le format demandé."))
                .export(command.fromDate(), command.toDate(), invoices, invoiceLines);
        return BillingMapper.toDto(accountingExport);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentDto> listPaymentsByReservation(UUID reservationId) {
        return loadPaymentPort.loadByReservationId(reservationId).stream().map(BillingMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<InvoiceDto> findInvoiceById(UUID invoiceId) {
        return loadInvoicePort.loadById(invoiceId).map(BillingMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvoiceDto> listInvoices() {
        return loadInvoicePort.loadAll().stream().map(BillingMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrichedInvoiceDto> listEnrichedInvoices() {
        List<Invoice> invoices = loadInvoicePort.loadAll();
        List<UUID> stayIds = invoices.stream().map(Invoice::stayId).toList();
        Map<UUID, LoadStayEnrichmentPort.StayEnrichment> enrichments =
                loadStayEnrichmentPort.loadByStayIds(stayIds);
        return invoices.stream()
                .map(inv -> buildEnrichedDto(inv, enrichments.get(inv.stayId())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EnrichedInvoiceDto> findEnrichedInvoiceById(UUID invoiceId) {
        return loadInvoicePort.loadById(invoiceId).map(inv -> {
            Map<UUID, LoadStayEnrichmentPort.StayEnrichment> enrichments =
                    loadStayEnrichmentPort.loadByStayIds(List.of(inv.stayId()));
            return buildEnrichedDto(inv, enrichments.get(inv.stayId()));
        });
    }

    private EnrichedInvoiceDto buildEnrichedDto(Invoice inv, LoadStayEnrichmentPort.StayEnrichment e) {
        return new EnrichedInvoiceDto(
                inv.id(), inv.stayId(), inv.invoiceNumber(), inv.issuedAt(),
                inv.amountHt(), inv.amountTva(), inv.amountTtc(), inv.currency(),
                inv.status(), inv.createdAt(), inv.updatedAt(),
                e != null ? e.reservationId() : null,
                e != null ? e.guestId()       : null,
                e != null ? e.guestFullName()  : null,
                e != null ? e.guestEmail()     : null,
                e != null ? e.roomNumber()     : null,
                e != null ? e.roomTypeName()   : null,
                e != null ? e.checkInDate()    : null,
                e != null ? e.checkOutDate()   : null
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<RefundDto> listRefundsByPayment(UUID paymentId) {
        return loadRefundPort.loadByPaymentId(paymentId).stream().map(BillingMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvoiceLineDto> listInvoiceLines(UUID invoiceId) {
        return loadInvoiceLinePort.loadByInvoiceId(invoiceId).stream().map(BillingMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountingJournalEntryDto> listJournalEntries() {
        return loadAccountingJournalEntryPort.loadAll().stream().map(BillingMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountingEntryLineDto> listJournalEntryLines(UUID journalEntryId) {
        return loadAccountingEntryLinePort.loadByJournalEntryId(journalEntryId).stream()
                .map(BillingMapper::toDto)
                .toList();
    }
}
