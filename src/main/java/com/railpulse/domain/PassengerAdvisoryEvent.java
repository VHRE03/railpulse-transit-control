package com.railpulse.domain;

import java.time.Instant;

/**
 * Passenger-facing message rendered on the LED display of a station. Intended
 * payload of the {@code rail.passenger.advisories} topic; offline displays
 * will be retried through {@code @RetryableTopic} in a later increment.
 */
public record PassengerAdvisoryEvent(
        String advisoryId,
        String stationId,
        String corridorId,
        String trainId,
        String displayMessage,
        int estimatedArrivalMinutes,
        Instant timestamp) {
}
