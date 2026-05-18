package com.toltect.hotelplatform.workflow.domain.saga.checkin.steps;

import com.toltect.hotelplatform.billing.application.command.IssueInvoiceCommand;
import com.toltect.hotelplatform.billing.domain.port.in.IssueInvoiceUseCase;
import com.toltect.hotelplatform.workflow.domain.saga.SagaStep;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Component
public class IssueInvoiceStep implements SagaStep {

    private final IssueInvoiceUseCase issueInvoiceUseCase;

    public IssueInvoiceStep(IssueInvoiceUseCase issueInvoiceUseCase) {
        this.issueInvoiceUseCase = issueInvoiceUseCase;
    }

    @Override
    public String name() { return "ISSUE_INVOICE"; }

    @Override
    public void execute(Map<String, String> context) {
        UUID stayId = UUID.fromString(context.get("stayId"));
        BigDecimal amount = new BigDecimal(context.getOrDefault("amount", "0.00"));
        String currency = context.getOrDefault("currency", "EUR");

        var invoice = issueInvoiceUseCase.issue(new IssueInvoiceCommand(stayId, amount, currency));
        context.put("invoiceId", invoice.id().toString());
    }

    @Override
    public void compensate(Map<String, String> context) {
        // Invoice voiding would require a VoidInvoiceUseCase; log as a no-op for now
        // since billing already has a separate refund flow used by BookingCancellationSaga
    }
}
