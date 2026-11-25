package com.railpulse.repository;

import com.railpulse.entity.DriverEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repository for drivers, duty status and train assignments. */
public interface DriverRepository extends JpaRepository<DriverEntity, String> {

    List<DriverEntity> findByOnDuty(boolean onDuty);

    List<DriverEntity> findByOnDutyTrue();

    Optional<DriverEntity> findByAssignedTrainId(String assignedTrainId);
}
