package com.railpulse.repository;

import com.railpulse.domain.TrainType;
import com.railpulse.entity.CorridorEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repository for rail corridors. */
public interface CorridorRepository extends JpaRepository<CorridorEntity, String> {

    List<CorridorEntity> findByTrainType(TrainType trainType);

    List<CorridorEntity> findByActiveTrue();

    List<CorridorEntity> findByActive(boolean active);
}
