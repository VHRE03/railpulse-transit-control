package com.railpulse.service;

import com.railpulse.domain.PassengerAdvisoryEvent;
import com.railpulse.domain.TrainStatus;
import com.railpulse.domain.TrainTelemetryEvent;
import com.railpulse.domain.TelemetryBurstRequestDTO;
import com.railpulse.entity.CorridorEntity;
import com.railpulse.entity.SafetyAlertEntity;
import com.railpulse.entity.ScheduleAuditEntity;
import com.railpulse.entity.StationEntity;
import com.railpulse.entity.TrainEntity;
import com.railpulse.exception.ResourceNotFoundException;
import com.railpulse.exception.StationDisplayOfflineException;
import com.railpulse.mapper.TransitMapper;
import com.railpulse.repository.CorridorRepository;
import com.railpulse.repository.ScheduleAuditRepository;
import com.railpulse.repository.StationRepository;
import com.railpulse.repository.TrainRepository;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Ingests train telemetry, persists the operational state in H2 and marks the
 * exact points where the events must be published to the {@code rail.*}
 * topics once Kafka is implemented.
 */
@Service
public class TelemetryIngestionService {

    private static final Logger log = LoggerFactory.getLogger(TelemetryIngestionService.class);

    private final TrainRepository trainRepository;
    private final CorridorRepository corridorRepository;
    private final StationRepository stationRepository;
    private final ScheduleAuditRepository scheduleAuditRepository;
    private final SafetyControlService safetyControlService;
    private final StationDisplayGateway stationDisplayGateway;
    private final TransitMapper transitMapper;

    public TelemetryIngestionService(TrainRepository trainRepository,
                                     CorridorRepository corridorRepository,
                                     StationRepository stationRepository,
                                     ScheduleAuditRepository scheduleAuditRepository,
                                     SafetyControlService safetyControlService,
                                     StationDisplayGateway stationDisplayGateway,
                                     TransitMapper transitMapper) {
        this.trainRepository = trainRepository;
        this.corridorRepository = corridorRepository;
        this.stationRepository = stationRepository;
        this.scheduleAuditRepository = scheduleAuditRepository;
        this.safetyControlService = safetyControlService;
        this.stationDisplayGateway = stationDisplayGateway;
        this.transitMapper = transitMapper;
    }

    /**
     * Processes a single telemetry reading: updates the train state in H2,
     * records a schedule audit entry, evaluates the safety rules and pushes an
     * arrival advisory to the station LED display when the train is dwelling.
     *
     * @return the list of safety alerts raised while processing this reading
     */
    public List<SafetyAlertEntity> processTelemetry(TrainTelemetryEvent event) {
        TrainEntity train = trainRepository.findById(event.trainId())
                .orElseThrow(() -> new ResourceNotFoundException("Train not found: " + event.trainId()));

        // 1. Update the current operational state of the train in H2.
        train.setCurrentStationId(event.currentStationId());
        if (event.nextStationId() != null) {
            train.setNextStationId(event.nextStationId());
        }
        train.setCurrentSpeedKmh(event.speedKmh());
        train.setDistanceToFrontTrainMeters(event.distanceToFrontTrainMeters());
        train.setStatus(event.emergencyBrakeEngaged() ? TrainStatus.EMERGENCY_BRAKE : TrainStatus.RUNNING);
        train.setLastUpdated(Instant.now());
        trainRepository.save(train);

        // 2. Record a simplified schedule audit entry (delay estimation heuristic).
        recordScheduleAudit(train, event.currentStationId());

        // 3. Evaluate the safety rules (minimum headway, speeding).
        List<SafetyAlertEntity> alerts = safetyControlService.evaluate(train);
        if (!alerts.isEmpty()) {
            log.warn("Safety alerts raised for train {}: {}",
                    train.getTrainId(),
                    alerts.stream().map(SafetyAlertEntity::getReason).toList());
        }

        // 4. Push an arrival advisory to the station LED display when dwelling.
        if (event.speedKmh() < 5.0) {
            pushArrivalAdvisory(train);
        }

        // TODO [Kafka Inc 1.3]: Publish 'event' to KafkaTopics.TRAIN_TELEMETRY (key = trainId)
        //  using a KafkaTemplate<String, TrainTelemetryEvent> configured with JSON serialization.

        // TODO [Kafka Inc 2.2]: Route priority traffic: EXPRESS trains should publish to
        //  KafkaTopics.EXPRESS_PRIORITY (or use a custom partitioner), and any payload that
        //  cannot be deserialized must be forwarded to KafkaTopics.TELEMETRY_DLT.

        return alerts;
    }

    /**
     * Accepts a raw (unparsed) telemetry payload for an existing train. The
     * base project only validates that the train exists and echoes the payload
     * size; parsing and persistence arrive with the Kafka increments.
     */
    public Map<String, Object> processRawPayload(String trainId, String payload) {
        TrainEntity train = trainRepository.findById(trainId)
                .orElseThrow(() -> new ResourceNotFoundException("Train not found: " + trainId));
        int payloadBytes = payload == null ? 0 : payload.getBytes(StandardCharsets.UTF_8).length;
        log.info("Raw telemetry payload accepted for train {} ({} bytes)", trainId, payloadBytes);

        // TODO [Kafka Inc 2.2]: publish the raw payload string to KafkaTopics.TRAIN_TELEMETRY
        //  and route unparsable payloads to KafkaTopics.TELEMETRY_DLT for inspection.

        return Map.of(
                "trainId", train.getTrainId(),
                "accepted", true,
                "payloadBytes", payloadBytes,
                "receivedAt", Instant.now().toString());
    }

    /**
     * Simulates a realistic burst of N telemetry readings for one train.
     * Designed to exercise producer batching (Inc 2.1/2.2) and Kafka Streams
     * windowed aggregation (Inc 5.x) once implemented.
     */
    public Map<String, Object> simulateBurst(TelemetryBurstRequestDTO request) {
        TrainEntity train = trainRepository.findById(request.trainId())
                .orElseThrow(() -> new ResourceNotFoundException("Train not found: " + request.trainId()));
        CorridorEntity corridor = corridorRepository.findById(train.getCorridorId())
                .orElseThrow(() -> new ResourceNotFoundException("Corridor not found: " + train.getCorridorId()));
        List<String> stationIds = stationRepository.findByCorridorIdOrderBySequenceOrderAsc(corridor.getCorridorId())
                .stream()
                .map(StationEntity::getStationId)
                .toList();
        if (stationIds.isEmpty()) {
            throw new IllegalStateException("Corridor " + corridor.getCorridorId() + " has no stations");
        }

        ThreadLocalRandom random = ThreadLocalRandom.current();
        int alertsRaised = 0;
        for (int i = 0; i < request.readings(); i++) {
            TrainTelemetryEvent reading = nextRealisticReading(train, corridor, stationIds, random, i);
            alertsRaised += processTelemetry(reading).size();
        }

        // TODO [Kafka Inc 2.1]: tune the producer for burst traffic before publishing these
        //  readings (linger.ms, batch.size, compression.type, buffer.memory) so the burst is
        //  sent as a small number of compressed batches.

        // TODO [Kafka Inc 5.1]: feed KafkaTopics.TRAIN_TELEMETRY into a Kafka Streams windowed
        //  topology that aggregates slow trains per corridor (< 20 km/h) and emits
        //  CorridorCongestionAlert events to KafkaTopics.EXPRESS_PRIORITY.

        TrainEntity updated = trainRepository.findById(request.trainId())
                .orElseThrow(() -> new ResourceNotFoundException("Train not found: " + request.trainId()));
        return Map.of(
                "trainId", updated.getTrainId(),
                "corridorId", updated.getCorridorId(),
                "readingsGenerated", request.readings(),
                "safetyAlertsRaised", alertsRaised,
                "finalSpeedKmh", updated.getCurrentSpeedKmh(),
                "finalDistanceToFrontTrainMeters", updated.getDistanceToFrontTrainMeters(),
                "finalStatus", updated.getStatus().name());
    }

    private TrainTelemetryEvent nextRealisticReading(TrainEntity train,
                                                     CorridorEntity corridor,
                                                     List<String> stationIds,
                                                     ThreadLocalRandom random,
                                                     int sequence) {
        double cruiseSpeed = corridor.getMaxAllowedSpeedKmh() * 0.8;
        double speedKmh = Math.round(random.nextDouble(cruiseSpeed * 0.4, cruiseSpeed) * 10.0) / 10.0;
        // Roughly one in six readings simulates an unsafe headway to trigger safety alerts.
        double distanceToFront = (sequence % 6 == 0)
                ? Math.round(random.nextDouble(30.0, 145.0) * 10.0) / 10.0
                : Math.round(random.nextDouble(160.0, 900.0) * 10.0) / 10.0;
        int currentIndex = stationIds.indexOf(train.getCurrentStationId());
        int position = currentIndex < 0 ? 0 : (currentIndex + 1) % stationIds.size();
        String currentStationId = stationIds.get(position);
        String nextStationId = stationIds.get((position + 1) % stationIds.size());
        return new TrainTelemetryEvent(
                java.util.UUID.randomUUID().toString(),
                train.getTrainId(),
                train.getTrainType(),
                corridor.getCorridorId(),
                currentStationId,
                nextStationId,
                speedKmh,
                distanceToFront,
                false,
                Instant.now());
    }

    private void recordScheduleAudit(TrainEntity train, String stationId) {
        CorridorEntity corridor = corridorRepository.findById(train.getCorridorId()).orElse(null);
        ScheduleAuditEntity audit = new ScheduleAuditEntity();
        audit.setTrainId(train.getTrainId());
        audit.setCorridorId(train.getCorridorId());
        audit.setStationId(stationId);
        audit.setDelaySeconds(estimateDelaySeconds(train, corridor));
        audit.setRecordedAt(Instant.now());
        scheduleAuditRepository.save(audit);

        // TODO [Kafka Inc 2.4]: build a ScheduleUpdateEvent via
        //  TransitMapper#toScheduleUpdateEvent and publish it to KafkaTopics.SCHEDULE_UPDATES.
    }

    private long estimateDelaySeconds(TrainEntity train, CorridorEntity corridor) {
        if (corridor == null) {
            return 0L;
        }
        if (train.getCurrentSpeedKmh() <= 5.0) {
            return 120L; // dwelling at a station
        }
        if (train.getCurrentSpeedKmh() < corridor.getMaxAllowedSpeedKmh() * 0.5) {
            return 45L; // running slow
        }
        return 0L;
    }

    private void pushArrivalAdvisory(TrainEntity train) {
        stationRepository.findById(train.getCurrentStationId()).ifPresentOrElse(station -> {
            PassengerAdvisoryEvent advisory = transitMapper.toPassengerAdvisoryEvent(train, station, 1);
            try {
                stationDisplayGateway.broadcastArrivalAdvisory(advisory);
            } catch (StationDisplayOfflineException ex) {
                // Today the failure is only logged and the advisory is dropped; once Kafka is
                // implemented the advisory will travel through rail.passenger.advisories and
                // be retried by the consumer instead.
                log.warn("Station display offline, advisory dropped for now: {}", ex.getMessage());
                // TODO [Kafka Inc 3.3]: replace this try/catch with a @KafkaListener on
                //  KafkaTopics.PASSENGER_ADVISORIES wrapped in a @RetryableTopic with
                //  exponential backoff and a DLT, so offline displays do not lose advisories.
            }
        }, () -> log.warn("Unknown station '{}' reported by train {}", train.getCurrentStationId(), train.getTrainId()));
    }
}
