package com.railpulse.service;

import com.railpulse.domain.TrainStatus;
import com.railpulse.entity.TrainEntity;
import com.railpulse.exception.ResourceNotFoundException;
import com.railpulse.repository.TrainRepository;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Simulates the track-side interlocking system: when invoked for a train, the
 * block signal of its track section is set to RED and the train is forced to
 * a full stop.
 */
@Service
public class InterlockingCommandService {

    private static final Logger log = LoggerFactory.getLogger(InterlockingCommandService.class);

    private final TrainRepository trainRepository;

    public InterlockingCommandService(TrainRepository trainRepository) {
        this.trainRepository = trainRepository;
    }

    /**
     * Forces a train to stop (signal RED) and returns the updated entity.
     *
     * @param trainId the train to stop
     * @param reason  human readable cause (usually the safety alert reason)
     */
    public TrainEntity forceStop(String trainId, String reason) {
        TrainEntity train = trainRepository.findById(trainId)
                .orElseThrow(() -> new ResourceNotFoundException("Train not found: " + trainId));
        train.setStatus(TrainStatus.EMERGENCY_BRAKE);
        train.setCurrentSpeedKmh(0.0);
        train.setLastUpdated(Instant.now());
        TrainEntity saved = trainRepository.save(train);
        log.warn("Interlocking set signal RED for train {} - reason: {}", trainId, reason);
        return saved;
    }

    // TODO [Kafka Inc 3.2]: replace this service entry point with a @KafkaListener on
    //  KafkaTopics.SAFETY_ALERTS configured with ContainerProperties.AckMode.MANUAL_IMMEDIATE,
    //  acknowledging the offset only AFTER the interlocking command has been applied, and
    //  forwarding poison records to KafkaTopics.TELEMETRY_DLT via a DefaultErrorHandler.
}
