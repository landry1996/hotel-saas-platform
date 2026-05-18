package com.toltect.hotelplatform.intelligence.infrastructure.scheduler;

import com.toltect.hotelplatform.intelligence.domain.port.in.BulkSegmentationUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Refreshes RFM segments for all guests nightly.
 * Running at 02:00 ensures segments are fresh for the morning operations team.
 */
@Component
public class SegmentationRefreshScheduler {

    private static final Logger log = LoggerFactory.getLogger(SegmentationRefreshScheduler.class);

    private final BulkSegmentationUseCase bulkSegmentationUseCase;

    public SegmentationRefreshScheduler(BulkSegmentationUseCase bulkSegmentationUseCase) {
        this.bulkSegmentationUseCase = bulkSegmentationUseCase;
    }

    @Scheduled(cron = "0 0 2 * * *")
    public void refreshAllSegments() {
        log.info("[INTELLIGENCE] Nightly segmentation refresh started");
        int count = bulkSegmentationUseCase.segmentAll();
        log.info("[INTELLIGENCE] Nightly segmentation complete — {} guests refreshed", count);
    }
}
