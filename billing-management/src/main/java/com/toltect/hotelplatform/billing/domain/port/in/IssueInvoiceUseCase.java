package com.toltect.hotelplatform.billing.domain.port.in;

import com.toltect.hotelplatform.billing.application.command.IssueInvoiceCommand;
import com.toltect.hotelplatform.billing.application.dto.InvoiceDto;

public interface IssueInvoiceUseCase {
    InvoiceDto issue(IssueInvoiceCommand command);
}
