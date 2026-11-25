package com.railpulse.domain;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * REST input for the telemetry burst simulator. Generates N realistic
 * readings for one train to exercise producer batching (Inc 2.1/2.2) and
 * Kafka Streams windowing (Inc 5.x).
 */
public record TelemetryBurstRequestDTO(
        @NotBlank(message = "trainId must not be blank") String trainId,
        @Min(value = 1, message = "readings must be at least 1")
        @Max(value = 500, message = "readings must not exceed 500")
        int readings) {
}
