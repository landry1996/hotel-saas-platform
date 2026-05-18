package com.toltect.hotelplatform.finance.infrastructure.web;

import com.toltect.hotelplatform.finance.application.command.ApproveRequestCommand;
import com.toltect.hotelplatform.finance.application.command.CreateApprovalRequestCommand;
import com.toltect.hotelplatform.finance.application.command.RejectRequestCommand;
import com.toltect.hotelplatform.finance.domain.port.in.ApprovalWorkflowUseCase;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/finance/approvals")
public class ApprovalWorkflowController {
    private final ApprovalWorkflowUseCase useCase;

    public ApprovalWorkflowController(ApprovalWorkflowUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    public Object create(@Valid @RequestBody CreateApprovalRequestCommand command) { return useCase.create(command); }

    @PostMapping("/approve")
    public Object approve(@Valid @RequestBody ApproveRequestCommand command) { return useCase.approve(command); }

    @PostMapping("/reject")
    public Object reject(@Valid @RequestBody RejectRequestCommand command) { return useCase.reject(command); }

    @GetMapping
    public Object list(@RequestParam UUID tenantId) { return useCase.list(tenantId); }
}
