package com.railpulse.entity;

import com.railpulse.domain.TrainType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A rail corridor (line) with a fixed rolling stock type and speed limit. */
@Entity
@Table(name = "corridors")
public class CorridorEntity {

    @Id
    @Column(name = "corridor_id", nullable = false, length = 64)
    private String corridorId;

    @Column(name = "name", nullable = false, length = 128)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "train_type", nullable = false, length = 16)
    private TrainType trainType;

    @Column(name = "max_allowed_speed_kmh", nullable = false)
    private double maxAllowedSpeedKmh;

    @Column(name = "active", nullable = false)
    private boolean active;

    public CorridorEntity() {
    }

    public CorridorEntity(String corridorId, String name, TrainType trainType, double maxAllowedSpeedKmh, boolean active) {
        this.corridorId = corridorId;
        this.name = name;
        this.trainType = trainType;
        this.maxAllowedSpeedKmh = maxAllowedSpeedKmh;
        this.active = active;
    }

    public String getCorridorId() {
        return corridorId;
    }

    public void setCorridorId(String corridorId) {
        this.corridorId = corridorId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public TrainType getTrainType() {
        return trainType;
    }

    public void setTrainType(TrainType trainType) {
        this.trainType = trainType;
    }

    public double getMaxAllowedSpeedKmh() {
        return maxAllowedSpeedKmh;
    }

    public void setMaxAllowedSpeedKmh(double maxAllowedSpeedKmh) {
        this.maxAllowedSpeedKmh = maxAllowedSpeedKmh;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
