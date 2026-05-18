package com.toltect.hotelplatform.billing.application.command;

import com.toltect.hotelplatform.billing.domain.model.AccountingExportFormat;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ExportAccountingCommand(
        @NotNull LocalDate fromDate,
        @NotNull LocalDate toDate,
        @NotNull AccountingExportFormat format
) {
}
