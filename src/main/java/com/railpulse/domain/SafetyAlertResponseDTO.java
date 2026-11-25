package com.railpulse.domain;

import java.time.Instant;

/** REST output describing a persisted safety alert. */
public record SafetyAlertResponseDTO(
        Long id,
        String alertId,
        String trainId,
        String corridorId,
        AlertSeverity severity,
        String reason,
        boolean resolved,
        Instant createdAt) {
}
