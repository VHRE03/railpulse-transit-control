package com.railpulse.domain;

import java.time.Instant;

/**
 * Safety violation detected by the safety control rules. Intended payload of
 * the {@code rail.safety.alerts} topic, consumed by the interlocking system
 * and the control-room dashboards.
 */
public record SafetyAlertEvent(
        String alertId,
        String trainId,
        String corridorId,
        AlertSeverity severity,
        String reason,
        double recordedSpeedKmh,
        double distanceMeters,
        Instant timestamp) {
}
