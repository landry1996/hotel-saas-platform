package com.toltect.hotelplatform.workflow.domain.saga.periodclosing.steps;

import com.toltect.hotelplatform.billing.domain.port.in.BillingQueryUseCase;
import com.toltect.hotelplatform.billing.application.dto.InvoiceDto;
import com.toltect.hotelplatform.workflow.domain.saga.SagaStep;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ValidateInvoicesStep implements SagaStep {

    private final BillingQueryUseCase billingQueryUseCase;

    public ValidateInvoicesStep(BillingQueryUseCase billingQueryUseCase) {
        this.billingQueryUseCase = billingQueryUseCase;
    }

    @Override
    public String name() { return "VALIDATE_INVOICES"; }

    @Override
    public void execute(Map<String, String> context) {
        List<InvoiceDto> invoices = billingQueryUseCase.listInvoices();
        long pendingCount = invoices.stream()
                .filter(i -> i.status() != null && i.status().name().equals("PAID"))
                .count();
        context.put("totalInvoices", String.valueOf(invoices.size()));
        context.put("paidInvoices", String.valueOf(pendingCount));

        List<String> unpaidIds = invoices.stream()
                .filter(i -> i.status() == null || !i.status().name().equals("PAID"))
                .map(i -> i.id().toString())
                .limit(10)
                .collect(Collectors.toList());

        if (!unpaidIds.isEmpty()) {
            context.put("unpaidInvoiceWarning", String.join(",", unpaidIds));
        }
    }

    @Override
    public void compensate(Map<String, String> context) {}
}
