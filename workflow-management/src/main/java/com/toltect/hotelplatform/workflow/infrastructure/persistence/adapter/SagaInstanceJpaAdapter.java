package com.toltect.hotelplatform.workflow.infrastructure.persistence.adapter;

import com.toltect.hotelplatform.workflow.domain.model.*;
import com.toltect.hotelplatform.workflow.domain.port.out.LoadSagaInstancePort;
import com.toltect.hotelplatform.workflow.domain.port.out.SaveSagaInstancePort;
import com.toltect.hotelplatform.workflow.infrastructure.persistence.entity.SagaInstanceJpaEntity;
import com.toltect.hotelplatform.workflow.infrastructure.persistence.entity.SagaStepEmbeddable;
import com.toltect.hotelplatform.workflow.infrastructure.persistence.repository.SagaInstanceJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class SagaInstanceJpaAdapter implements SaveSagaInstancePort, LoadSagaInstancePort {

    private final SagaInstanceJpaRepository repository;

    public SagaInstanceJpaAdapter(SagaInstanceJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public SagaInstance save(SagaInstance instance) {
        return toDomain(repository.save(toEntity(instance)));
    }

    @Override
    public Optional<SagaInstance> loadById(UUID sagaId) {
        return repository.findById(sagaId).map(this::toDomain);
    }

    @Override
    public List<SagaInstance> loadByCorrelationId(UUID correlationId) {
        return repository.findByCorrelationId(correlationId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<SagaInstance> loadByType(SagaType type) {
        return repository.findByType(type.name()).stream().map(this::toDomain).toList();
    }

    @Override
    public List<SagaInstance> loadByState(SagaState state) {
        return repository.findByState(state.name()).stream().map(this::toDomain).toList();
    }

    @Override
    public List<SagaInstance> loadAll() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }

    private SagaInstanceJpaEntity toEntity(SagaInstance s) {
        SagaInstanceJpaEntity e = new SagaInstanceJpaEntity();
        e.setId(s.id());
        e.setCorrelationId(s.correlationId());
        e.setType(s.type().name());
        e.setState(s.state().name());
        e.setCurrentStepIndex(s.currentStepIndex());
        e.setContextJson(s.contextJson());
        e.setSteps(s.steps().stream().map(r -> {
            SagaStepEmbeddable emb = new SagaStepEmbeddable();
            emb.setStepIndex(r.stepIndex());
            emb.setStepName(r.stepName());
            emb.setStatus(r.status().name());
            emb.setExecutedAt(r.executedAt());
            emb.setErrorMessage(r.errorMessage());
            return emb;
        }).toList());
        e.setCreatedAt(s.createdAt());
        e.setUpdatedAt(s.updatedAt());
        return e;
    }

    private SagaInstance toDomain(SagaInstanceJpaEntity e) {
        List<SagaStepRecord> steps = e.getSteps().stream()
                .map(emb -> new SagaStepRecord(
                        emb.getStepIndex(),
                        emb.getStepName(),
                        SagaStepStatus.valueOf(emb.getStatus()),
                        emb.getExecutedAt(),
                        emb.getErrorMessage()))
                .toList();
        return new SagaInstance(e.getId(), e.getCorrelationId(),
                SagaType.valueOf(e.getType()), SagaState.valueOf(e.getState()),
                e.getCurrentStepIndex(), e.getContextJson(), steps,
                e.getCreatedAt(), e.getUpdatedAt());
    }
}
