package com.railpulse.mapper;

import com.railpulse.domain.CrewShiftEvent;
import com.railpulse.domain.DriverResponseDTO;
import com.railpulse.domain.PassengerAdvisoryEvent;
import com.railpulse.domain.SafetyAlertEvent;
import com.railpulse.domain.SafetyAlertResponseDTO;
import com.railpulse.domain.ScheduleUpdateEvent;
import com.railpulse.domain.StationResponseDTO;
import com.railpulse.domain.TrainResponseDTO;
import com.railpulse.domain.TrainStatus;
import com.railpulse.domain.TrainTelemetryEvent;
import com.railpulse.entity.DriverEntity;
import com.railpulse.entity.SafetyAlertEntity;
import com.railpulse.entity.ScheduleAuditEntity;
import com.railpulse.entity.StationEntity;
import com.railpulse.entity.TrainEntity;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Spring component converting between JPA entities, REST DTOs and the domain
 * event records that will become the JSON payloads of the {@code rail.*}
 * topics once Kafka is implemented.
 */
@Component
public class TransitMapper {

    // ------------------------------------------------------------------
    // Entity -> REST DTO
    // ------------------------------------------------------------------

    public TrainResponseDTO toTrainResponse(TrainEntity entity) {
        return new TrainResponseDTO(
                entity.getTrainId(),
                entity.getTrainType(),
                entity.getCorridorId(),
                entity.getCurrentStationId(),
                entity.getNextStationId(),
                entity.getCurrentDriverId(),
                entity.getCurrentSpeedKmh(),
                entity.getDistanceToFrontTrainMeters(),
                entity.getStatus(),
                entity.getLastUpdated());
    }

    public StationResponseDTO toStationResponse(StationEntity entity) {
        return new StationResponseDTO(
                entity.getStationId(),
                entity.getName(),
                entity.getCorridorId(),
                entity.getSequenceOrder(),
                entity.getKilometerMarker(),
                entity.isDisplayOnline());
    }

    public SafetyAlertResponseDTO toSafetyAlertResponse(SafetyAlertEntity entity) {
        return new SafetyAlertResponseDTO(
                entity.getId(),
                entity.getAlertId(),
                entity.getTrainId(),
                entity.getCorridorId(),
                entity.getSeverity(),
                entity.getReason(),
                entity.isResolved(),
                entity.getCreatedAt());
    }

    public DriverResponseDTO toDriverResponse(DriverEntity entity) {
        return new DriverResponseDTO(
                entity.getDriverId(),
                entity.getFullName(),
                entity.getLicenseCategory(),
                entity.getAssignedTrainId(),
                entity.isOnDuty(),
                entity.getShiftStartedAt());
    }

    // ------------------------------------------------------------------
    // Entity -> Domain event (future rail.* topic payloads)
    // ------------------------------------------------------------------

    public TrainTelemetryEvent toTelemetryEvent(TrainEntity entity) {
        return new TrainTelemetryEvent(
                UUID.randomUUID().toString(),
                entity.getTrainId(),
                entity.getTrainType(),
                entity.getCorridorId(),
                entity.getCurrentStationId(),
                entity.getNextStationId(),
                entity.getCurrentSpeedKmh(),
                entity.getDistanceToFrontTrainMeters(),
                entity.getStatus() == TrainStatus.EMERGENCY_BRAKE,
                Instant.now());
    }

    public SafetyAlertEvent toSafetyAlertEvent(SafetyAlertEntity alert, TrainEntity train) {
        return new SafetyAlertEvent(
                alert.getAlertId(),
                alert.getTrainId(),
                alert.getCorridorId(),
                alert.getSeverity(),
                alert.getReason(),
                train != null ? train.getCurrentSpeedKmh() : 0.0,
                train != null ? train.getDistanceToFrontTrainMeters() : 0.0,
                Instant.now());
    }

    public ScheduleUpdateEvent toScheduleUpdateEvent(ScheduleAuditEntity audit) {
        Instant actualArrival = audit.getRecordedAt();
        Instant scheduledArrival = actualArrival.minusSeconds(audit.getDelaySeconds());
        return new ScheduleUpdateEvent(
                UUID.randomUUID().toString(),
                audit.getTrainId(),
                audit.getCorridorId(),
                audit.getStationId(),
                scheduledArrival,
                actualArrival,
                audit.getDelaySeconds());
    }

    public PassengerAdvisoryEvent toPassengerAdvisoryEvent(TrainEntity train, StationEntity station, int estimatedArrivalMinutes) {
        String displayMessage = "%s arriving at %s in about %d minute(s)"
                .formatted(train.getTrainId(), station.getName(), estimatedArrivalMinutes);
        return new PassengerAdvisoryEvent(
                UUID.randomUUID().toString(),
                station.getStationId(),
                station.getCorridorId(),
                train.getTrainId(),
                displayMessage,
                estimatedArrivalMinutes,
                Instant.now());
    }

    public CrewShiftEvent toCrewShiftEvent(TrainEntity train, String stationId, String action) {
        return new CrewShiftEvent(
                UUID.randomUUID().toString(),
                train.getTrainId(),
                train.getCurrentDriverId(),
                stationId,
                action,
                Instant.now());
    }
}
