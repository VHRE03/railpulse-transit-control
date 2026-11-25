package com.railpulse.domain;

import java.time.Instant;

/**
 * Crew roistering event (handover, start or end of shift). Intended payload
 * of the {@code rail.crew.shifts} topic, published only after the related
 * database transaction commits.
 */
public record CrewShiftEvent(
        String shiftEventId,
        String trainId,
        String driverId,
        String stationId,
        String action,
        Instant timestamp) {
}
