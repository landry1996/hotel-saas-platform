package com.toltect.hotelplatform.workflow.domain.port.out;

import com.toltect.hotelplatform.workflow.domain.model.SagaInstance;

public interface SaveSagaInstancePort {
    SagaInstance save(SagaInstance instance);
}
