package com.toltect.hotelplatform.intelligence.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * RFM-computed segment assignment for a guest.
 * Persisted and refreshed by the segmentation engine on every stay event or daily batch.
 */
public record GuestSegment(
        UUID id,
        UUID guestId,
        SegmentType segment,
        int rfmScore,
        int recencyScore,
        int frequencyScore,
        int monetaryScore,
        OffsetDateTime computedAt,
        OffsetDateTime validUntil,
        String tenantCode
) {
    public static GuestSegment create(UUID guestId,
                                      SegmentType segment,
                                      int recency, int frequency, int monetary,
                                      String tenantCode) {
        OffsetDateTime now = OffsetDateTime.now();
        return new GuestSegment(
                UUID.randomUUID(), guestId,
                segment, recency + frequency + monetary,
                recency, frequency, monetary,
                now, now.plusDays(1),
                tenantCode);
    }

    public GuestSegment refresh(SegmentType newSegment,
                                int recency, int frequency, int monetary) {
        OffsetDateTime now = OffsetDateTime.now();
        return new GuestSegment(
                this.id, this.guestId,
                newSegment, recency + frequency + monetary,
                recency, frequency, monetary,
                now, now.plusDays(1),
                this.tenantCode);
    }

    public boolean isExpired() {
        return validUntil != null && OffsetDateTime.now().isAfter(validUntil);
    }
}
