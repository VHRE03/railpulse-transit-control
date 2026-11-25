package com.railpulse.repository;

import com.railpulse.entity.ScheduleAuditEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repository for arrival/delay audit entries. */
public interface ScheduleAuditRepository extends JpaRepository<ScheduleAuditEntity, Long> {

    List<ScheduleAuditEntity> findByTrainId(String trainId);

    List<ScheduleAuditEntity> findByCorridorId(String corridorId);

    List<ScheduleAuditEntity> findByStationId(String stationId);
}
