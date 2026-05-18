package com.toltect.hotelplatform.billing.application.service;

import com.toltect.hotelplatform.billing.domain.event.GuestCheckedInBillingHandledEventMarker;
import com.toltect.hotelplatform.billing.domain.event.InvoiceIssuedEvent;
import com.toltect.hotelplatform.billing.domain.model.Invoice;
import com.toltect.hotelplatform.billing.domain.model.InvoiceStatus;
import com.toltect.hotelplatform.billing.domain.port.out.SaveInvoicePort;
import com.toltect.hotelplatform.billing.domain.strategy.InvoiceNumberGenerationStrategy;
import com.toltect.hotelplatform.booking.domain.event.GuestCheckedInEvent;
import com.toltect.hotelplatform.booking.domain.port.in.BookingQueryUseCase;
import com.toltect.hotelplatform.shared.kernel.domain.DomainEventPublisher;
import com.toltect.hotelplatform.shared.kernel.ids.UuidGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
public class GuestCheckInBillingListener {

    private final BookingQueryUseCase bookingQueryUseCase;
    private final SaveInvoicePort saveInvoicePort;
    private final InvoiceNumberGenerationStrategy invoiceNumberGenerationStrategy;
    private final DomainEventPublisher domainEventPublisher;


    @EventListener
    @Transactional
    public void onGuestCheckedIn(GuestCheckedInEvent event) {
        bookingQueryUseCase.findReservationById(event.reservationId()).ifPresent(reservation -> {
            OffsetDateTime now = OffsetDateTime.now();
            BigDecimal amountHt = reservation.montantTotal();
            Invoice invoice = new Invoice(
                    UuidGenerator.newUuid(),
                    event.stayId(),
                    invoiceNumberGenerationStrategy.nextInvoiceNumber(),
                    now,
                    amountHt,
                    BigDecimal.ZERO,
                    amountHt,
                    reservation.devise(),
                    InvoiceStatus.DRAFT,
                    now,
                    now
            );
            Invoice saved = saveInvoicePort.save(invoice);
            domainEventPublisher.publish(new InvoiceIssuedEvent(saved.id(), saved.stayId(), saved.invoiceNumber(), saved.amountHt(), saved.amountTva(), saved.amountTtc(), saved.currency(), Instant.now()));
            domainEventPublisher.publish(new GuestCheckedInBillingHandledEventMarker(event.stayId(), Instant.now()));
        });
    }
}
