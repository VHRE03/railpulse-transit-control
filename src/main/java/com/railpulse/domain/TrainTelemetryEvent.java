package com.railpulse.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

/**
 * Domain event carrying a single telemetry reading of an in-service train.
 *
 * <p>This record is the intended JSON payload of the
 * {@code rail.train.telemetry} topic.</p>
 */
public record TrainTelemetryEvent(
        @NotBlank(message = "eventId must not be blank") String eventId,
        @NotBlank(message = "trainId must not be blank") String trainId,
        @NotNull(message = "trainType must not be null") TrainType trainType,
        @NotBlank(message = "corridorId must not be blank") String corridorId,
        @NotBlank(message = "currentStationId must not be blank") String currentStationId,
        String nextStationId,
        double speedKmh,
        double distanceToFrontTrainMeters,
        boolean emergencyBrakeEngaged,
        @NotNull(message = "timestamp must not be null") Instant timestamp) {
}
