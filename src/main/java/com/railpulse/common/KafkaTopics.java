package com.railpulse.common;

/**
 * Canonical names of every Kafka topic used by the RailPulse platform.
 *
 * <p>The topics are not created yet; the {@code NewTopic} beans will be
 * declared in a {@code KafkaConfig} class during {@code // TODO [Kafka Inc 1.2]}.</p>
 */
public final class KafkaTopics {

    /** Raw telemetry readings published by every in-service train. */
    public static final String TRAIN_TELEMETRY = "rail.train.telemetry";

    /** Arrival time updates used by the schedule reconciliation job. */
    public static final String SCHEDULE_UPDATES = "rail.schedule.updates";

    /** Passenger-facing advisories displayed on station LED screens. */
    public static final String PASSENGER_ADVISORIES = "rail.passenger.advisories";

    /** Safety violations (unsafe headway, speeding, emergency brakes). */
    public static final String SAFETY_ALERTS = "rail.safety.alerts";

    /** Driver handover and shift changes. */
    public static final String CREW_SHIFTS = "rail.crew.shifts";

    /** High-priority channel for express corridor traffic and congestion alerts. */
    public static final String EXPRESS_PRIORITY = "rail.express.priority";

    /** Dead letter topic for telemetry records that cannot be processed. */
    public static final String TELEMETRY_DLT = "rail.telemetry.dlt";

    private KafkaTopics() {
    }
}
