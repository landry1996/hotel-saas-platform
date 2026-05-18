package com.toltect.hotelplatform.intelligence.domain.port.out;

import com.toltect.hotelplatform.intelligence.domain.model.GuestRecommendation;
import com.toltect.hotelplatform.intelligence.domain.model.RecommendationStatus;

import java.util.List;
import java.util.UUID;

public interface LoadGuestRecommendationPort {
    List<GuestRecommendation> loadByGuestIdAndStatus(UUID guestId, RecommendationStatus status);
}
