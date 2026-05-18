package com.toltect.hotelplatform.workflow.domain.saga.checkin.steps;

import com.toltect.hotelplatform.loyalty.application.command.EarnPointsCommand;
import com.toltect.hotelplatform.loyalty.domain.port.in.EarnPointsUseCase;
import com.toltect.hotelplatform.workflow.domain.saga.SagaStep;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class EarnCheckInPointsStep implements SagaStep {

    private static final int CHECK_IN_POINTS = 100;

    private final EarnPointsUseCase earnPointsUseCase;

    public EarnCheckInPointsStep(EarnPointsUseCase earnPointsUseCase) {
        this.earnPointsUseCase = earnPointsUseCase;
    }

    @Override
    public String name() { return "EARN_CHECK_IN_POINTS"; }

    @Override
    public void execute(Map<String, String> context) {
        UUID guestId = UUID.fromString(context.get("guestId"));
        String reservationId = context.get("reservationId");

        var account = earnPointsUseCase.earn(new EarnPointsCommand(
                guestId, CHECK_IN_POINTS, reservationId, "Check-in bonus points"));
        context.put("loyaltyAccountId", account.id().toString());
    }

    @Override
    public void compensate(Map<String, String> context) {
        // Points debit would require a DebitPointsUseCase; idempotency key prevents duplicates
    }
}
