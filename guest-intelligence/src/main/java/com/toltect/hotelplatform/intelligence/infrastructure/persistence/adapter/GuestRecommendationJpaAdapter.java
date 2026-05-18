package com.toltect.hotelplatform.intelligence.infrastructure.persistence.adapter;

import com.toltect.hotelplatform.intelligence.domain.model.GuestRecommendation;
import com.toltect.hotelplatform.intelligence.domain.model.RecommendationStatus;
import com.toltect.hotelplatform.intelligence.domain.model.RecommendationType;
import com.toltect.hotelplatform.intelligence.domain.port.out.LoadGuestRecommendationPort;
import com.toltect.hotelplatform.intelligence.domain.port.out.SaveGuestRecommendationPort;
import com.toltect.hotelplatform.intelligence.infrastructure.persistence.entity.GuestRecommendationJpaEntity;
import com.toltect.hotelplatform.intelligence.infrastructure.persistence.repository.GuestRecommendationJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class GuestRecommendationJpaAdapter
        implements LoadGuestRecommendationPort, SaveGuestRecommendationPort {

    private final GuestRecommendationJpaRepository repository;

    public GuestRecommendationJpaAdapter(GuestRecommendationJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<GuestRecommendation> loadByGuestIdAndStatus(UUID guestId, RecommendationStatus status) {
        return repository.findByGuestIdAndStatus(guestId, status.name())
                .stream().map(this::toDomain).toList();
    }

    @Override
    public List<GuestRecommendation> saveAll(List<GuestRecommendation> recommendations) {
        List<GuestRecommendationJpaEntity> entities = recommendations.stream()
                .map(this::toEntity).toList();
        return repository.saveAll(entities).stream().map(this::toDomain).toList();
    }

    private GuestRecommendation toDomain(GuestRecommendationJpaEntity e) {
        return new GuestRecommendation(e.getId(), e.getGuestId(),
                RecommendationType.valueOf(e.getRecommendationType()),
                e.getTitle(), e.getBody(), e.getPriority(),
                RecommendationStatus.valueOf(e.getStatus()),
                e.getCreatedAt(), e.getExpiresAt());
    }

    private GuestRecommendationJpaEntity toEntity(GuestRecommendation r) {
        GuestRecommendationJpaEntity e = new GuestRecommendationJpaEntity();
        e.setId(r.id());
        e.setGuestId(r.guestId());
        e.setRecommendationType(r.type().name());
        e.setTitle(r.title());
        e.setBody(r.body());
        e.setPriority(r.priority());
        e.setStatus(r.status().name());
        e.setCreatedAt(r.createdAt());
        e.setExpiresAt(r.expiresAt());
        return e;
    }
}
