package com.railpulse.repository;

import com.railpulse.entity.SafetyAlertEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repository for persisted safety alerts. */
public interface SafetyAlertRepository extends JpaRepository<SafetyAlertEntity, Long> {

    List<SafetyAlertEntity> findByResolvedFalse();

    List<SafetyAlertEntity> findByResolvedFalseOrderByCreatedAtDesc();

    List<SafetyAlertEntity> findByResolved(boolean resolved);

    List<SafetyAlertEntity> findByTrainId(String trainId);

    List<SafetyAlertEntity> findByCorridorId(String corridorId);
}
