package com.railpulse.domain;

/** Severity classification of a safety alert. */
public enum AlertSeverity {
    LOW,
    MEDIUM,
    HIGH,
    /** Requires immediate interlocking intervention (signal to RED). */
    CRITICAL
}
