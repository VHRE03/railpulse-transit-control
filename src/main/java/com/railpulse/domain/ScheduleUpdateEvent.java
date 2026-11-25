package com.railpulse.domain;

import java.time.Instant;

/**
 * Arrival-time update for one train at one station. Intended payload of the
 * {@code rail.schedule.updates} topic, consumed by the schedule
 * reconciliation job.
 */
public record ScheduleUpdateEvent(
        String eventId,
        String trainId,
        String corridorId,
        String stationId,
        Instant scheduledArrival,
        Instant actualArrival,
        long delaySeconds) {
}
