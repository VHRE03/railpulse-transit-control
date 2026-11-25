package com.railpulse.entity;

import com.railpulse.domain.TrainStatus;
import com.railpulse.domain.TrainType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** A train in service, with its latest known telemetry state. */
@Entity
@Table(name = "trains")
public class TrainEntity {

    @Id
    @Column(name = "train_id", nullable = false, length = 64)
    private String trainId;

    @Enumerated(EnumType.STRING)
    @Column(name = "train_type", nullable = false, length = 16)
    private TrainType trainType;

    @Column(name = "corridor_id", nullable = false, length = 64)
    private String corridorId;

    @Column(name = "current_station_id", length = 64)
    private String currentStationId;

    @Column(name = "next_station_id", length = 64)
    private String nextStationId;

    @Column(name = "current_driver_id", length = 64)
    private String currentDriverId;

    @Column(name = "current_speed_kmh", nullable = false)
    private double currentSpeedKmh;

    @Column(name = "distance_to_front_train_meters", nullable = false)
    private double distanceToFrontTrainMeters;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 24)
    private TrainStatus status;

    @Column(name = "last_updated", nullable = false)
    private Instant lastUpdated;

    public TrainEntity() {
    }

    public String getTrainId() {
        return trainId;
    }

    public void setTrainId(String trainId) {
        this.trainId = trainId;
    }

    public TrainType getTrainType() {
        return trainType;
    }

    public void setTrainType(TrainType trainType) {
        this.trainType = trainType;
    }

    public String getCorridorId() {
        return corridorId;
    }

    public void setCorridorId(String corridorId) {
        this.corridorId = corridorId;
    }

    public String getCurrentStationId() {
        return currentStationId;
    }

    public void setCurrentStationId(String currentStationId) {
        this.currentStationId = currentStationId;
    }

    public String getNextStationId() {
        return nextStationId;
    }

    public void setNextStationId(String nextStationId) {
        this.nextStationId = nextStationId;
    }

    public String getCurrentDriverId() {
        return currentDriverId;
    }

    public void setCurrentDriverId(String currentDriverId) {
        this.currentDriverId = currentDriverId;
    }

    public double getCurrentSpeedKmh() {
        return currentSpeedKmh;
    }

    public void setCurrentSpeedKmh(double currentSpeedKmh) {
        this.currentSpeedKmh = currentSpeedKmh;
    }

    public double getDistanceToFrontTrainMeters() {
        return distanceToFrontTrainMeters;
    }

    public void setDistanceToFrontTrainMeters(double distanceToFrontTrainMeters) {
        this.distanceToFrontTrainMeters = distanceToFrontTrainMeters;
    }

    public TrainStatus getStatus() {
        return status;
    }

    public void setStatus(TrainStatus status) {
        this.status = status;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
