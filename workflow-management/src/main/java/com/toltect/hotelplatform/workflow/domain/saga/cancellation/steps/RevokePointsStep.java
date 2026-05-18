package com.toltect.hotelplatform.workflow.domain.saga.cancellation.steps;

import com.toltect.hotelplatform.loyalty.application.command.EarnPointsCommand;
import com.toltect.hotelplatform.loyalty.domain.port.in.EarnPointsUseCase;
import com.toltect.hotelplatform.workflow.domain.event.SagaCompensationRequiredEvent;
import com.toltect.hotelplatform.workflow.domain.model.SagaType;
import com.toltect.hotelplatform.workflow.domain.saga.SagaStep;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Component
public class RevokePointsStep implements SagaStep {

    private final EarnPointsUseCase earnPointsUseCase;
    private final ApplicationEventPublisher eventPublisher;

    public RevokePointsStep(EarnPointsUseCase earnPointsUseCase,
                            ApplicationEventPublisher eventPublisher) {
        this.earnPointsUseCase = earnPointsUseCase;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public String name() { return "REVOKE_POINTS"; }

    @Override
    public void execute(Map<String, String> context) {
        UUID guestId = UUID.fromString(context.get("guestId"));
        String reservationId = context.get("reservationId");
        int pointsToRevoke = Integer.parseInt(context.getOrDefault("pointsEarned", "0"));

        if (pointsToRevoke <= 0) {
            context.put("pointsRevocationSkipped", "true");
            return;
        }

        earnPointsUseCase.earn(new EarnPointsCommand(
                guestId, -pointsToRevoke, reservationId, "Points revoked — reservation cancelled"));
        context.put("pointsRevoked", String.valueOf(pointsToRevoke));
    }

    @Override
    public void compensate(Map<String, String> context) {
        if ("true".equals(context.get("pointsRevocationSkipped"))) {
            return;
        }
        // Points were debited from the guest's loyalty balance. Re-crediting requires
        // ops to verify the guest's balance and issue a manual credit if appropriate.
        String pointsRevoked = context.getOrDefault("pointsRevoked", "unknown");
        eventPublisher.publishEvent(new SagaCompensationRequiredEvent(
                UUID.fromString(context.getOrDefault("sagaId", UUID.randomUUID().toString())),
                SagaType.BOOKING_CANCELLATION,
                UUID.fromString(context.get("reservationId")),
                name(),
                "Points revocation of " + pointsRevoked + " pts for guest "
                        + context.get("guestId") + " cannot be automatically reversed. "
                        + "Manual loyalty credit required.",
                Map.copyOf(context),
                Instant.now()
        ));
    }
}
