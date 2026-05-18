package com.toltect.hotelplatform.workflow.application.service;

import com.toltect.hotelplatform.workflow.application.dto.SagaInstanceDto;
import com.toltect.hotelplatform.workflow.application.dto.SagaStepDto;
import com.toltect.hotelplatform.workflow.domain.model.SagaInstance;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SagaMapper {

    public SagaInstanceDto toDto(SagaInstance s) {
        List<SagaStepDto> steps = s.steps().stream()
                .map(r -> new SagaStepDto(r.stepIndex(), r.stepName(), r.status(), r.executedAt(), r.errorMessage()))
                .toList();
        return new SagaInstanceDto(s.id(), s.correlationId(), s.type(), s.state(),
                s.currentStepIndex(), steps, s.createdAt(), s.updatedAt());
    }
}
