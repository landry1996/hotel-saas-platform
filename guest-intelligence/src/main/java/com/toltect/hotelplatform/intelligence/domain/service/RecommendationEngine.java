package com.toltect.hotelplatform.intelligence.domain.service;

import com.toltect.hotelplatform.intelligence.domain.model.GuestRecommendation;
import com.toltect.hotelplatform.intelligence.domain.model.RecommendationType;
import com.toltect.hotelplatform.intelligence.domain.model.SegmentType;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Generates personalised recommendations based on segment, loyalty tier and stay history.
 *
 * Rules are intentionally explicit (no ML needed at this stage).
 * When a recommendation engine / CDP is wired in, replace the rule list with a scoring call.
 */
@Component
public class RecommendationEngine {

    public List<GuestRecommendation> generate(UUID guestId,
                                              SegmentType segment,
                                              String loyaltyTier,
                                              int completedStays,
                                              boolean hasLoyaltyAccount) {
        List<GuestRecommendation> recs = new ArrayList<>();

        switch (segment) {
            case NEW -> {
                if (!hasLoyaltyAccount) {
                    recs.add(GuestRecommendation.create(guestId,
                            RecommendationType.LOYALTY_ENROLL,
                            "Join our Loyalty Programme",
                            "Earn points on every stay and unlock exclusive member benefits. "
                                    + "Enrol today — it's free!",
                            10, 30));
                }
                recs.add(GuestRecommendation.create(guestId,
                        RecommendationType.UPSELL_SPA,
                        "Treat Yourself — 15% Off Spa Services",
                        "Welcome! Enjoy a special first-stay discount on all spa treatments.",
                        8, 14));
            }

            case CHURNED -> recs.add(GuestRecommendation.create(guestId,
                    RecommendationType.COMEBACK_OFFER,
                    "We Miss You — Exclusive Return Offer",
                    "It's been a while! Book your next stay and receive a complimentary room upgrade.",
                    10, 60));

            case AT_RISK -> {
                recs.add(GuestRecommendation.create(guestId,
                        RecommendationType.EARLY_BOOKING_DISCOUNT,
                        "Book Early, Save More",
                        "Reserve your next stay 30 days in advance and save 20%.",
                        9, 45));
                recs.add(GuestRecommendation.create(guestId,
                        RecommendationType.UPSELL_DINING,
                        "Exclusive Dining Experience",
                        "Enjoy our Chef's Table experience — available only for returning guests.",
                        6, 30));
            }

            case REGULAR -> {
                recs.add(GuestRecommendation.create(guestId,
                        RecommendationType.UPSELL_SPA,
                        "Relax & Recharge",
                        "Book a spa session during your next stay for a truly restful experience.",
                        5, 30));
                if (isCloseToNextTier(loyaltyTier, completedStays)) {
                    recs.add(GuestRecommendation.create(guestId,
                            RecommendationType.LOYALTY_TIER_UPGRADE,
                            "You're Close to the Next Loyalty Tier!",
                            "Just a few more stays and you'll unlock Silver member benefits.",
                            7, 30));
                }
            }

            case VIP_PROSPECT -> {
                recs.add(GuestRecommendation.create(guestId,
                        RecommendationType.LOYALTY_TIER_UPGRADE,
                        "Gold Status Is Within Reach",
                        "You're almost there! One more qualifying stay unlocks Gold member perks.",
                        9, 30));
                recs.add(GuestRecommendation.create(guestId,
                        RecommendationType.UPSELL_LATE_CHECKOUT,
                        "Extend Your Stay — Complimentary Late Check-Out",
                        "As a valued guest, enjoy a complimentary late check-out on your next visit.",
                        7, 30));
            }

            case PREMIUM -> {
                if ("PLATINUM".equals(loyaltyTier)) {
                    recs.add(GuestRecommendation.create(guestId,
                            RecommendationType.EXCLUSIVE_BENEFIT,
                            "Platinum Exclusive — Suite Upgrade Available",
                            "A suite upgrade is reserved exclusively for you on your next booking.",
                            10, 30));
                } else {
                    recs.add(GuestRecommendation.create(guestId,
                            RecommendationType.LOYALTY_TIER_UPGRADE,
                            "Platinum Status Awaits",
                            "You're in our top guest tier — achieve Platinum for the ultimate experience.",
                            8, 30));
                }
                recs.add(GuestRecommendation.create(guestId,
                        RecommendationType.UPSELL_DINING,
                        "Reserve Our Chef's Table",
                        "As a Premium guest, enjoy priority access to our exclusive dining experience.",
                        6, 30));
            }
        }

        return recs;
    }

    private boolean isCloseToNextTier(String loyaltyTier, int completedStays) {
        if ("STANDARD".equals(loyaltyTier) && completedStays >= 3) return true;
        if ("SILVER".equals(loyaltyTier) && completedStays >= 8) return true;
        return "GOLD".equals(loyaltyTier) && completedStays >= 18;
    }
}
