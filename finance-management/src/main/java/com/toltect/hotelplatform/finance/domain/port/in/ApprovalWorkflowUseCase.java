package com.toltect.hotelplatform.finance.domain.port.in;

import com.toltect.hotelplatform.finance.application.command.ApproveRequestCommand;
import com.toltect.hotelplatform.finance.application.command.CreateApprovalRequestCommand;
import com.toltect.hotelplatform.finance.application.command.RejectRequestCommand;
import com.toltect.hotelplatform.finance.application.dto.ApprovalRequestDto;

import java.util.List;
import java.util.UUID;

public interface ApprovalWorkflowUseCase {
    ApprovalRequestDto create(CreateApprovalRequestCommand command);
    ApprovalRequestDto approve(ApproveRequestCommand command);
    ApprovalRequestDto reject(RejectRequestCommand command);
    List<ApprovalRequestDto> list(UUID tenantId);
}
