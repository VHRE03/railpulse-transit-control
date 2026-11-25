package com.railpulse.service;

import com.railpulse.domain.CrewHandoverRequestDTO;
import com.railpulse.entity.DriverEntity;
import com.railpulse.entity.TrainEntity;
import com.railpulse.exception.CrewHandoverException;
import com.railpulse.exception.ResourceNotFoundException;
import com.railpulse.repository.DriverRepository;
import com.railpulse.repository.TrainRepository;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Validates drivers and performs train handovers in H2. The whole handover is
 * transactional: if any step fails (e.g. {@code incomingDriverId =
 * "INVALID-DRIVER"}), every change performed so far is rolled back.
 */
@Service
public class CrewManagementService {

    private static final Logger log = LoggerFactory.getLogger(CrewManagementService.class);

    private final DriverRepository driverRepository;
    private final TrainRepository trainRepository;

    public CrewManagementService(DriverRepository driverRepository, TrainRepository trainRepository) {
        this.driverRepository = driverRepository;
        this.trainRepository = trainRepository;
    }

    /**
     * Performs a driver handover on a train inside a single transaction:
     * <ol>
     *   <li>Detaches the outgoing driver from the train.</li>
     *   <li>Validates the incoming driver (deliberately fails for
     *       {@code "INVALID-DRIVER"} to test the rollback in Inc 4.3).</li>
     *   <li>Assigns the incoming driver and updates the train.</li>
     * </ol>
     *
     * @return the incoming driver entity after the handover
     */
    @Transactional
    public DriverEntity handover(CrewHandoverRequestDTO request) {
        TrainEntity train = trainRepository.findById(request.trainId())
                .orElseThrow(() -> new ResourceNotFoundException("Train not found: " + request.trainId()));

        DriverEntity outgoing = driverRepository.findById(request.outgoingDriverId())
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found: " + request.outgoingDriverId()));
        if (!request.trainId().equals(outgoing.getAssignedTrainId())) {
            throw new CrewHandoverException(
                    "Driver " + outgoing.getDriverId() + " is not assigned to train " + request.trainId());
        }

        // Detach the outgoing driver first: if the incoming driver turns out to be
        // invalid, this change must be rolled back together with the rest of the handover.
        outgoing.setAssignedTrainId(null);
        outgoing.setOnDuty(false);
        outgoing.setShiftStartedAt(null);
        driverRepository.save(outgoing);

        DriverEntity incoming = resolveIncomingDriver(request.incomingDriverId(), request.trainId());
        incoming.setAssignedTrainId(request.trainId());
        incoming.setOnDuty(true);
        incoming.setShiftStartedAt(Instant.now());
        driverRepository.save(incoming);

        train.setCurrentDriverId(incoming.getDriverId());
        train.setLastUpdated(Instant.now());
        trainRepository.save(train);

        // TODO [Kafka Inc 4.3]: publish a CrewShiftEvent (built with
        //  TransitMapper#toCrewShiftEvent) to KafkaTopics.CREW_SHIFTS only AFTER this
        //  transaction commits, using the transactional outbox pattern so the database
        //  write and the event publication stay atomic.

        log.info("Handover completed on train {}: {} -> {}",
                train.getTrainId(), outgoing.getDriverId(), incoming.getDriverId());
        return incoming;
    }

    private DriverEntity resolveIncomingDriver(String incomingDriverId, String trainId) {
        if ("INVALID-DRIVER".equals(incomingDriverId)) {
            // Intentional failure used to verify the transactional rollback in Inc 4.3.
            throw new CrewHandoverException(
                    "Incoming driver 'INVALID-DRIVER' is not a licensed driver; rolling back the handover");
        }
        DriverEntity incoming = driverRepository.findById(incomingDriverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found: " + incomingDriverId));
        if (incoming.isOnDuty() || incoming.getAssignedTrainId() != null) {
            throw new CrewHandoverException(
                    "Driver " + incomingDriverId + " is not available for a handover (already on duty)");
        }
        return incoming;
    }
}
