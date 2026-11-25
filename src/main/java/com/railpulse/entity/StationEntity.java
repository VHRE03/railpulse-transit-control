package com.railpulse.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * A station on a corridor. {@code displayOnline} reflects the state of the
 * LED passenger display and drives the failure behaviour of the
 * {@code StationDisplayGateway}.
 */
@Entity
@Table(name = "stations")
public class StationEntity {

    @Id
    @Column(name = "station_id", nullable = false, length = 64)
    private String stationId;

    @Column(name = "name", nullable = false, length = 128)
    private String name;

    @Column(name = "corridor_id", nullable = false, length = 64)
    private String corridorId;

    @Column(name = "sequence_order", nullable = false)
    private int sequenceOrder;

    @Column(name = "kilometer_marker", nullable = false)
    private double kilometerMarker;

    @Column(name = "display_online", nullable = false)
    private boolean displayOnline;

    public StationEntity() {
    }

    public StationEntity(String stationId, String name, String corridorId, int sequenceOrder, double kilometerMarker, boolean displayOnline) {
        this.stationId = stationId;
        this.name = name;
        this.corridorId = corridorId;
        this.sequenceOrder = sequenceOrder;
        this.kilometerMarker = kilometerMarker;
        this.displayOnline = displayOnline;
    }

    public String getStationId() {
        return stationId;
    }

    public void setStationId(String stationId) {
        this.stationId = stationId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCorridorId() {
        return corridorId;
    }

    public void setCorridorId(String corridorId) {
        this.corridorId = corridorId;
    }

    public int getSequenceOrder() {
        return sequenceOrder;
    }

    public void setSequenceOrder(int sequenceOrder) {
        this.sequenceOrder = sequenceOrder;
    }

    public double getKilometerMarker() {
        return kilometerMarker;
    }

    public void setKilometerMarker(double kilometerMarker) {
        this.kilometerMarker = kilometerMarker;
    }

    public boolean isDisplayOnline() {
        return displayOnline;
    }

    public void setDisplayOnline(boolean displayOnline) {
        this.displayOnline = displayOnline;
    }
}
