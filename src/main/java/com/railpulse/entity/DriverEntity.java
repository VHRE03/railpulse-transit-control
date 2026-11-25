package com.railpulse.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** A licensed driver, optionally assigned to a train and on duty. */
@Entity
@Table(name = "drivers")
public class DriverEntity {

    @Id
    @Column(name = "driver_id", nullable = false, length = 64)
    private String driverId;

    @Column(name = "full_name", nullable = false, length = 128)
    private String fullName;

    @Column(name = "license_category", nullable = false, length = 16)
    private String licenseCategory;

    @Column(name = "assigned_train_id", length = 64)
    private String assignedTrainId;

    @Column(name = "on_duty", nullable = false)
    private boolean onDuty;

    @Column(name = "shift_started_at")
    private Instant shiftStartedAt;

    public DriverEntity() {
    }

    public DriverEntity(String driverId, String fullName, String licenseCategory, String assignedTrainId, boolean onDuty, Instant shiftStartedAt) {
        this.driverId = driverId;
        this.fullName = fullName;
        this.licenseCategory = licenseCategory;
        this.assignedTrainId = assignedTrainId;
        this.onDuty = onDuty;
        this.shiftStartedAt = shiftStartedAt;
    }

    public String getDriverId() {
        return driverId;
    }

    public void setDriverId(String driverId) {
        this.driverId = driverId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getLicenseCategory() {
        return licenseCategory;
    }

    public void setLicenseCategory(String licenseCategory) {
        this.licenseCategory = licenseCategory;
    }

    public String getAssignedTrainId() {
        return assignedTrainId;
    }

    public void setAssignedTrainId(String assignedTrainId) {
        this.assignedTrainId = assignedTrainId;
    }

    public boolean isOnDuty() {
        return onDuty;
    }

    public void setOnDuty(boolean onDuty) {
        this.onDuty = onDuty;
    }

    public Instant getShiftStartedAt() {
        return shiftStartedAt;
    }

    public void setShiftStartedAt(Instant shiftStartedAt) {
        this.shiftStartedAt = shiftStartedAt;
    }
}
