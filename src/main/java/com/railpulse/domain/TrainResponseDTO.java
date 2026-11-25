package com.railpulse.domain;

import java.time.Instant;

/** REST output describing the current telemetry state of a train. */
public record TrainResponseDTO(
        String trainId,
        TrainType trainType,
        String corridorId,
        String currentStationId,
        String nextStationId,
        String currentDriverId,
        double currentSpeedKmh,
        double distanceToFrontTrainMeters,
        TrainStatus status,
        Instant lastUpdated) {
}
