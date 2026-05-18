package com.toltect.hotelplatform.billing.application.service;

import com.toltect.hotelplatform.billing.domain.event.InvoiceIssuedEvent;
import com.toltect.hotelplatform.billing.domain.model.Invoice;
import com.toltect.hotelplatform.billing.domain.model.InvoiceStatus;
import com.toltect.hotelplatform.billing.domain.port.out.LoadInvoicePort;
import com.toltect.hotelplatform.billing.domain.port.out.SaveInvoicePort;
import com.toltect.hotelplatform.booking.domain.event.GuestCheckedOutEvent;
import com.toltect.hotelplatform.shared.kernel.domain.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
public class GuestCheckOutBillingListener {
    private final LoadInvoicePort loadInvoicePort;
    private final SaveInvoicePort saveInvoicePort;
    private final DomainEventPublisher domainEventPublisher;


    @EventListener
    @Transactional
    public void onGuestCheckedOut(GuestCheckedOutEvent event) {
        loadInvoicePort.loadByStayId(event.stayId()).ifPresent(draft -> {
            if (draft.status() != InvoiceStatus.DRAFT) return;
            OffsetDateTime now = OffsetDateTime.now();
            Invoice issued = new Invoice(draft.id(), draft.stayId(), draft.invoiceNumber(), draft.issuedAt(),
                    draft.amountHt(), draft.amountTva(), draft.amountTtc(), draft.currency(),
                    InvoiceStatus.ISSUED, draft.createdAt(), now);
            Invoice saved = saveInvoicePort.save(issued);
            domainEventPublisher.publish(new InvoiceIssuedEvent(saved.id(), saved.stayId(), saved.invoiceNumber(),
                    saved.amountHt(), saved.amountTva(), saved.amountTtc(), saved.currency(), Instant.now()));
        });
    }
}
