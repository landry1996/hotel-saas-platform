package com.toltect.hotelplatform.platform.core.domain.port.out;

import com.toltect.hotelplatform.platform.core.domain.model.SupportAccessRequest;

public interface SaveSupportAccessRequestPort {
    SupportAccessRequest save(SupportAccessRequest request);
}
