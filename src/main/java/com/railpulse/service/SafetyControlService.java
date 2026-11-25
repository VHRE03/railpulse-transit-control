package com.railpulse.service;

import com.railpulse.domain.AlertSeverity;
import com.railpulse.entity.CorridorEntity;
import com.railpulse.entity.SafetyAlertEntity;
import com.railpulse.entity.TrainEntity;
import com.railpulse.mapper.TransitMapper;
import com.railpulse.repository.CorridorRepository;
import com.railpulse.repository.SafetyAlertRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Evaluates the safety rules for the current state of a train and persists
 * every violation as a {@link SafetyAlertEntity} in H2. The publication of
 * the corresponding {@code SafetyAlertEvent} is a Kafka increment.
 */
@Service
public class SafetyControlService {

    private static final Logger log = LoggerFactory.getLogger(SafetyControlService.class);

    /** Minimum safe distance (meters) between two consecutive trains. */
    public static final double MIN_SAFE_DISTANCE_METERS = 150.0;

    private final CorridorRepository corridorRepository;
    private final SafetyAlertRepository safetyAlertRepository;
    private final TransitMapper transitMapper;

    public SafetyControlService(CorridorRepository corridorRepository,
                                SafetyAlertRepository safetyAlertRepository,
                                TransitMapper transitMapper) {
        this.corridorRepository = corridorRepository;
        this.safetyAlertRepository = safetyAlertRepository;
        this.transitMapper = transitMapper;
    }

    /**
     * Evaluates both safety rules for a train:
     * <ol>
     *   <li>Unsafe headway: distance to the leading train below
     *       {@link #MIN_SAFE_DISTANCE_METERS} (a distance of 0 or less means
     *       "no leading train reported").</li>
     *   <li>Speeding: speed above the maximum allowed speed of the corridor.</li>
     * </ol>
     *
     * @return the alerts persisted for this evaluation (possibly empty)
     */
    public List<SafetyAlertEntity> evaluate(TrainEntity train) {
        List<SafetyAlertEntity> alerts = new ArrayList<>();
        CorridorEntity corridor = corridorRepository.findById(train.getCorridorId()).orElse(null);

        // Rule 1: insufficient distance to the train in front.
        double distance = train.getDistanceToFrontTrainMeters();
        if (distance > 0 && distance < MIN_SAFE_DISTANCE_METERS) {
            AlertSeverity severity = train.getCurrentSpeedKmh() > 40.0 ? AlertSeverity.CRITICAL : AlertSeverity.HIGH;
            String reason = "Unsafe headway: %.1f m to the leading train (minimum %.1f m)"
                    .formatted(distance, MIN_SAFE_DISTANCE_METERS);
            alerts.add(persistAlert(train, severity, reason));
        }

        // Rule 2: speeding on the corridor.
        if (corridor != null && train.getCurrentSpeedKmh() > corridor.getMaxAllowedSpeedKmh()) {
            String reason = "Speeding: %.1f km/h over the %.1f km/h limit of corridor %s"
                    .formatted(train.getCurrentSpeedKmh(), corridor.getMaxAllowedSpeedKmh(), corridor.getCorridorId());
            alerts.add(persistAlert(train, AlertSeverity.HIGH, reason));
        }

        return alerts;
    }

    private SafetyAlertEntity persistAlert(TrainEntity train, AlertSeverity severity, String reason) {
        SafetyAlertEntity alert = new SafetyAlertEntity();
        alert.setAlertId(UUID.randomUUID().toString());
        alert.setTrainId(train.getTrainId());
        alert.setCorridorId(train.getCorridorId());
        alert.setSeverity(severity);
        alert.setReason(reason);
        alert.setResolved(false);
        alert.setCreatedAt(Instant.now());
        SafetyAlertEntity saved = safetyAlertRepository.save(alert);
        log.warn("Safety alert persisted: [{}] {}", saved.getSeverity(), saved.getReason());

        // TODO [Kafka Inc 2.3]: publish a SafetyAlertEvent (TransitMapper#toSafetyAlertEvent)
        //  to KafkaTopics.SAFETY_ALERTS so downstream systems react in real time.

        // TODO [Kafka Inc 3.1]: a dedicated consumer must react to rail.safety.alerts and
        //  invoke InterlockingCommandService to set the block signal to RED.

        return saved;
    }
}
