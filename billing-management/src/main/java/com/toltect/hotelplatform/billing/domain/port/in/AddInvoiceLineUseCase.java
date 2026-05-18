package com.toltect.hotelplatform.billing.domain.port.in;

import com.toltect.hotelplatform.billing.application.command.AddInvoiceLineCommand;
import com.toltect.hotelplatform.billing.application.dto.InvoiceLineDto;

public interface AddInvoiceLineUseCase {
    InvoiceLineDto addLine(AddInvoiceLineCommand command);
}
