package com.toltect.hotelplatform.identity.access.domain.port.out;

import com.toltect.hotelplatform.identity.access.domain.model.MfaEnrollment;

public interface SaveMfaEnrollmentPort {
    MfaEnrollment save(MfaEnrollment enrollment);
}
