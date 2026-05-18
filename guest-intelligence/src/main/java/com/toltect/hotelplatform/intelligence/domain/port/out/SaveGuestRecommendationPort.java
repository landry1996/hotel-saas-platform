package com.toltect.hotelplatform.intelligence.domain.port.out;

import com.toltect.hotelplatform.intelligence.domain.model.GuestRecommendation;

import java.util.List;

public interface SaveGuestRecommendationPort {
    List<GuestRecommendation> saveAll(List<GuestRecommendation> recommendations);
}
