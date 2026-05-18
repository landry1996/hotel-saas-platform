package com.toltect.hotelplatform.revenue.infrastructure.persistence;

import com.toltect.hotelplatform.revenue.domain.model.RevenueRecommendation;
import com.toltect.hotelplatform.revenue.domain.port.out.LoadRevenueRecommendationPort;
import com.toltect.hotelplatform.revenue.domain.port.out.SaveRevenueRecommendationPort;
import com.toltect.hotelplatform.revenue.infrastructure.persistence.entity.RevenueRecommendationJpaEntity;
import com.toltect.hotelplatform.revenue.infrastructure.persistence.repository.RevenueRecommendationJpaRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Component
public class RevenueRecommendationJpaAdapter implements SaveRevenueRecommendationPort, LoadRevenueRecommendationPort {

    private final RevenueRecommendationJpaRepository repo;

    public RevenueRecommendationJpaAdapter(RevenueRecommendationJpaRepository repo) {
        this.repo = repo;
    }

    @Override
    public RevenueRecommendation save(RevenueRecommendation r) {
        return toDomain(repo.save(toEntity(r)));
    }

    @Override
    public List<RevenueRecommendation> loadByRoomTypeAndDateRange(UUID roomTypeId, LocalDate from, LocalDate to) {
        return repo.findByRoomTypeIdAndTargetDateBetween(roomTypeId, from, to)
                .stream().map(this::toDomain).toList();
    }

    private RevenueRecommendation toDomain(RevenueRecommendationJpaEntity e) {
        return new RevenueRecommendation(
                e.getId(), e.getRoomTypeId(), e.getTargetDate(),
                e.getBaseRate(), e.getRecommendedRate(), e.getYieldMultiplier(),
                e.getDemandLevel(), e.getPredictedOccupancyRate(),
                e.getRationale(), e.getStatus(), e.getGeneratedAt(), e.getCreatedAt());
    }

    private RevenueRecommendationJpaEntity toEntity(RevenueRecommendation r) {
        RevenueRecommendationJpaEntity e = new RevenueRecommendationJpaEntity();
        e.setId(r.id()); e.setRoomTypeId(r.roomTypeId()); e.setTargetDate(r.targetDate());
        e.setBaseRate(r.baseRate()); e.setRecommendedRate(r.recommendedRate());
        e.setYieldMultiplier(r.yieldMultiplier()); e.setDemandLevel(r.demandLevel());
        e.setPredictedOccupancyRate(r.predictedOccupancyRate());
        e.setRationale(r.rationale()); e.setStatus(r.status());
        e.setGeneratedAt(r.generatedAt()); e.setCreatedAt(r.createdAt());
        return e;
    }
}
