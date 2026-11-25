package com.railpulse.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Audit entry of a train arrival at a station, including the estimated delay.
 * It is the future source of the {@code rail.schedule.updates} events.
 */
@Entity
@Table(name = "schedule_audit")
public class ScheduleAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "train_id", nullable = false, length = 64)
    private String trainId;

    @Column(name = "corridor_id", nullable = false, length = 64)
    private String corridorId;

    @Column(name = "station_id", nullable = false, length = 64)
    private String stationId;

    @Column(name = "delay_seconds", nullable = false)
    private long delaySeconds;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    public ScheduleAuditEntity() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTrainId() {
        return trainId;
    }

    public void setTrainId(String trainId) {
        this.trainId = trainId;
    }

    public String getCorridorId() {
        return corridorId;
    }

    public void setCorridorId(String corridorId) {
        this.corridorId = corridorId;
    }

    public String getStationId() {
        return stationId;
    }

    public void setStationId(String stationId) {
        this.stationId = stationId;
    }

    public long getDelaySeconds() {
        return delaySeconds;
    }

    public void setDelaySeconds(long delaySeconds) {
        this.delaySeconds = delaySeconds;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(Instant recordedAt) {
        this.recordedAt = recordedAt;
    }
}
