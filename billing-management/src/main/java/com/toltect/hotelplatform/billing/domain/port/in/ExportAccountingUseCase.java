package com.toltect.hotelplatform.billing.domain.port.in;

import com.toltect.hotelplatform.billing.application.command.ExportAccountingCommand;
import com.toltect.hotelplatform.billing.application.dto.AccountingExportDto;

public interface ExportAccountingUseCase {
    AccountingExportDto export(ExportAccountingCommand command);
}
