package com.railpulse.repository;

import com.railpulse.domain.TrainStatus;
import com.railpulse.domain.TrainType;
import com.railpulse.entity.TrainEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repository for trains and their latest telemetry state. */
public interface TrainRepository extends JpaRepository<TrainEntity, String> {

    List<TrainEntity> findByCorridorId(String corridorId);

    List<TrainEntity> findByCorridorIdOrderByTrainIdAsc(String corridorId);

    List<TrainEntity> findByTrainType(TrainType trainType);

    List<TrainEntity> findByStatus(TrainStatus status);
}
