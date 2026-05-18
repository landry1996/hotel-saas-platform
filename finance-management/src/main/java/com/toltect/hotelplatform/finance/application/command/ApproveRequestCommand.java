package com.toltect.hotelplatform.finance.application.command;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ApproveRequestCommand(@NotNull UUID approvalRequestId, @NotNull UUID approverId, String note) {}
