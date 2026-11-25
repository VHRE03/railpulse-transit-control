package com.railpulse.domain;

import jakarta.validation.constraints.NotBlank;

/**
 * REST input for a driver handover on a train.
 *
 * <p>Sending {@code incomingDriverId = "INVALID-DRIVER"} deliberately fails the
 * operation so the transactional rollback can be exercised (Inc 4.3).</p>
 */
public record CrewHandoverRequestDTO(
        @NotBlank(message = "trainId must not be blank") String trainId,
        @NotBlank(message = "outgoingDriverId must not be blank") String outgoingDriverId,
        @NotBlank(message = "incomingDriverId must not be blank") String incomingDriverId,
        @NotBlank(message = "stationId must not be blank") String stationId) {
}
