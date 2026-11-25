package com.railpulse.domain;

import java.time.Instant;

/**
 * Aggregated congestion alert for a corridor, produced by the future Kafka
 * Streams windowed topology over {@code rail.train.telemetry} and published
 * to {@code rail.express.priority}.
 */
public record CorridorCongestionAlert(
        String corridorId,
        long slowTrainCount,
        double averageSpeedKmh,
        Instant windowStart,
        Instant windowEnd) {
}
