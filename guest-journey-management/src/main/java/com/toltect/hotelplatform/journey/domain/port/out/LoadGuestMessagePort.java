package com.toltect.hotelplatform.journey.domain.port.out;

import com.toltect.hotelplatform.journey.domain.model.GuestMessage;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadGuestMessagePort {
    Optional<GuestMessage> loadById(UUID messageId);
    List<GuestMessage> loadByStayId(UUID stayId);
}
