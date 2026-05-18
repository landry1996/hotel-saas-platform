package com.toltect.hotelplatform.distribution.domain.port.in;

import com.toltect.hotelplatform.distribution.application.dto.ExternalReservationDto;

import java.util.List;
import java.util.UUID;

public interface ImportExternalReservationUseCase {
    List<ExternalReservationDto> importReservations(UUID channelId);
    List<ExternalReservationDto> listImported(UUID channelId);
}
