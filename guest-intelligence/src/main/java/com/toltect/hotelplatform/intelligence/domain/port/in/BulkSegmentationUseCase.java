package com.toltect.hotelplatform.intelligence.domain.port.in;

public interface BulkSegmentationUseCase {
    /** Segments all guests in the current tenant. Returns the number processed. */
    int segmentAll();
}
