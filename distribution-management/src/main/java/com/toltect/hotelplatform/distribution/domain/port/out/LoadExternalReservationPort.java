package com.toltect.hotelplatform.distribution.domain.port.out;

import com.toltect.hotelplatform.distribution.domain.model.ExternalReservation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadExternalReservationPort {
    Optional<ExternalReservation> loadByChannelAndRef(UUID channelId, String externalRef);
    List<ExternalReservation> loadByChannelId(UUID channelId);
}
