package com.toltect.hotelplatform.intelligence.domain.service;

import com.toltect.hotelplatform.intelligence.domain.model.SegmentType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Pure RFM scoring engine — no Spring dependencies beyond @Component.
 *
 * Recency  (R): days since last completed stay  → 0–5
 * Frequency (F): count of completed stays        → 0–5
 * Monetary  (M): total spend (base currency)     → 0–5
 *
 * Segment is derived from R+F+M (0–15) with tie-breaking rules.
 */
@Component
public class GuestSegmentationEngine {

    public int scoreRecency(long daysSinceLastStay) {
        if (daysSinceLastStay < 0)   return 0;  // never stayed
        if (daysSinceLastStay <= 30)  return 5;
        if (daysSinceLastStay <= 90)  return 4;
        if (daysSinceLastStay <= 180) return 3;
        if (daysSinceLastStay <= 365) return 2;
        return 1;
    }

    public int scoreFrequency(int completedStays) {
        if (completedStays <= 0)  return 0;
        if (completedStays == 1)  return 1;
        if (completedStays <= 3)  return 2;
        if (completedStays <= 6)  return 3;
        if (completedStays <= 10) return 4;
        return 5;
    }

    public int scoreMonetary(BigDecimal totalSpent) {
        if (totalSpent == null || totalSpent.compareTo(BigDecimal.ZERO) <= 0) return 0;
        double v = totalSpent.doubleValue();
        if (v < 500)    return 1;
        if (v < 1500)   return 2;
        if (v < 5000)   return 3;
        if (v < 15000)  return 4;
        return 5;
    }

    /**
     * Classifies the guest given individual RFM scores (each 0–5).
     */
    public SegmentType classify(int r, int f, int m) {
        // Guest with zero completed stays is always NEW
        if (f == 0) return SegmentType.NEW;

        int rfm = r + f + m;

        if (rfm >= 13) return SegmentType.PREMIUM;
        if (rfm >= 10) return SegmentType.VIP_PROSPECT;
        if (rfm >= 7)  return SegmentType.REGULAR;

        // Low rfm (< 7): determine CHURNED vs AT_RISK vs NEW
        if (r <= 1)    return SegmentType.CHURNED;    // haven't visited in > 1 year
        if (f == 1)    return SegmentType.NEW;         // single visit, recent
        return SegmentType.AT_RISK;
    }
}
