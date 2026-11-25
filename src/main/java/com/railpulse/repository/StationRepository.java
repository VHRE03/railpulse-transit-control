package com.railpulse.repository;

import com.railpulse.entity.StationEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repository for stations, including LED display state queries. */
public interface StationRepository extends JpaRepository<StationEntity, String> {

    List<StationEntity> findByCorridorId(String corridorId);

    List<StationEntity> findByCorridorIdOrderBySequenceOrderAsc(String corridorId);

    List<StationEntity> findByDisplayOnline(boolean displayOnline);

    List<StationEntity> findByDisplayOnlineFalse();

    List<StationEntity> findByDisplayOnlineTrue();
}
