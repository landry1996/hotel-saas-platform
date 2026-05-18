package com.toltect.hotelplatform.platform.core.domain.model;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public enum SaasPlan {

    STARTER(
        EnumSet.of(
            PlanFeature.GUEST_MANAGEMENT,
            PlanFeature.ROOM_INVENTORY,
            PlanFeature.BOOKING,
            PlanFeature.BILLING,
            PlanFeature.NOTIFICATIONS_EMAIL
        ),
        Map.of(
            MeterKey.RESERVATIONS,       500L,
            MeterKey.GUESTS,             1_000L,
            MeterKey.API_CALLS,          10_000L,
            MeterKey.NOTIFICATIONS_SENT, 2_000L,
            MeterKey.INVOICES_ISSUED,    500L
        )
    ),

    BUSINESS(
        EnumSet.of(
            PlanFeature.GUEST_MANAGEMENT,
            PlanFeature.ROOM_INVENTORY,
            PlanFeature.BOOKING,
            PlanFeature.BILLING,
            PlanFeature.NOTIFICATIONS_EMAIL,
            PlanFeature.PRICING,
            PlanFeature.LOYALTY,
            PlanFeature.RESTAURANT,
            PlanFeature.DISTRIBUTION,
            PlanFeature.REPORTING_BASIC,
            PlanFeature.NOTIFICATIONS_SMS,
            PlanFeature.SERVICE_OPS,
            PlanFeature.CONCIERGE
        ),
        Map.of(
            MeterKey.RESERVATIONS,           5_000L,
            MeterKey.GUESTS,                 20_000L,
            MeterKey.API_CALLS,              100_000L,
            MeterKey.NOTIFICATIONS_SENT,     20_000L,
            MeterKey.INVOICES_ISSUED,        5_000L,
            MeterKey.LOYALTY_TRANSACTIONS,   50_000L,
            MeterKey.DISTRIBUTION_SYNCS,     10_000L
        )
    ),

    ENTERPRISE(
        EnumSet.allOf(PlanFeature.class),
        Map.of(
            MeterKey.RESERVATIONS,           Long.MAX_VALUE,
            MeterKey.GUESTS,                 Long.MAX_VALUE,
            MeterKey.API_CALLS,              Long.MAX_VALUE,
            MeterKey.NOTIFICATIONS_SENT,     Long.MAX_VALUE,
            MeterKey.INVOICES_ISSUED,        Long.MAX_VALUE,
            MeterKey.LOYALTY_TRANSACTIONS,   Long.MAX_VALUE,
            MeterKey.DISTRIBUTION_SYNCS,     Long.MAX_VALUE,
            MeterKey.ACTIVE_STAFF_MEMBERS,   Long.MAX_VALUE
        )
    );

    private final Set<PlanFeature> features;
    private final Map<MeterKey, Long> meterLimits;

    SaasPlan(Set<PlanFeature> features, Map<MeterKey, Long> meterLimits) {
        this.features = EnumSet.copyOf(features);
        Map<MeterKey, Long> limits = new EnumMap<>(MeterKey.class);
        limits.putAll(meterLimits);
        this.meterLimits = limits;
    }

    public boolean includes(PlanFeature feature) {
        return features.contains(feature);
    }

    public long limitFor(MeterKey key) {
        return meterLimits.getOrDefault(key, 0L);
    }

    public Set<PlanFeature> features() { return features; }
    public Map<MeterKey, Long> meterLimits() { return meterLimits; }
}
