package com.railpulse.domain;

/** Operational status of a train at a given point in time. */
public enum TrainStatus {
    /** Train is moving normally along its corridor. */
    RUNNING,
    /** Train is held at a platform or signal. */
    STOPPED,
    /** Train engaged the emergency brake (safety event). */
    EMERGENCY_BRAKE,
    /** Train is withdrawn from service for maintenance. */
    MAINTENANCE
}
