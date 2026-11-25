package com.railpulse.domain;

import java.time.Instant;

/** REST output describing a driver, duty status and train assignment. */
public record DriverResponseDTO(
        String driverId,
        String fullName,
        String licenseCategory,
        String assignedTrainId,
        boolean onDuty,
        Instant shiftStartedAt) {
}
