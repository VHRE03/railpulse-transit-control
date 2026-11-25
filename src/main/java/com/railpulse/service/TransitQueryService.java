package com.railpulse.service;

import com.railpulse.domain.DriverResponseDTO;
import com.railpulse.domain.SafetyAlertResponseDTO;
import com.railpulse.domain.StationResponseDTO;
import com.railpulse.domain.TrainResponseDTO;
import com.railpulse.entity.SafetyAlertEntity;
import com.railpulse.entity.StationEntity;
import com.railpulse.entity.TrainEntity;
import com.railpulse.exception.ResourceNotFoundException;
import com.railpulse.mapper.TransitMapper;
import com.railpulse.repository.DriverRepository;
import com.railpulse.repository.SafetyAlertRepository;
import com.railpulse.repository.StationRepository;
import com.railpulse.repository.TrainRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Read-side queries over the H2 state: trains, stations, drivers and safety
 * alerts. These endpoints must keep working unchanged once Kafka streaming
 * is added on top of the platform.
 */
@Service
@Transactional(readOnly = true)
public class TransitQueryService {

    private final TrainRepository trainRepository;
    private final StationRepository stationRepository;
    private final DriverRepository driverRepository;
    private final SafetyAlertRepository safetyAlertRepository;
    private final TransitMapper transitMapper;

    public TransitQueryService(TrainRepository trainRepository,
                               StationRepository stationRepository,
                               DriverRepository driverRepository,
                               SafetyAlertRepository safetyAlertRepository,
                               TransitMapper transitMapper) {
        this.trainRepository = trainRepository;
        this.stationRepository = stationRepository;
        this.driverRepository = driverRepository;
        this.safetyAlertRepository = safetyAlertRepository;
        this.transitMapper = transitMapper;
    }

    public List<TrainResponseDTO> getAllTrains() {
        return trainRepository.findAll().stream()
                .map(transitMapper::toTrainResponse)
                .toList();
    }

    public List<TrainResponseDTO> getTrainsByCorridor(String corridorId) {
        return trainRepository.findByCorridorIdOrderByTrainIdAsc(corridorId).stream()
                .map(transitMapper::toTrainResponse)
                .toList();
    }

    public TrainResponseDTO getTrain(String trainId) {
        return trainRepository.findById(trainId)
                .map(transitMapper::toTrainResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Train not found: " + trainId));
    }

    public List<StationResponseDTO> getAllStations() {
        return stationRepository.findAll().stream()
                .map(transitMapper::toStationResponse)
                .toList();
    }

    public List<StationResponseDTO> getStationsByCorridor(String corridorId) {
        return stationRepository.findByCorridorIdOrderBySequenceOrderAsc(corridorId).stream()
                .map(transitMapper::toStationResponse)
                .toList();
    }

    public StationResponseDTO getStation(String stationId) {
        return stationRepository.findById(stationId)
                .map(transitMapper::toStationResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Station not found: " + stationId));
    }

    public List<SafetyAlertResponseDTO> getAllSafetyAlerts() {
        return safetyAlertRepository.findAll().stream()
                .map(transitMapper::toSafetyAlertResponse)
                .toList();
    }

    public List<SafetyAlertResponseDTO> getActiveSafetyAlerts() {
        return safetyAlertRepository.findByResolvedFalseOrderByCreatedAtDesc().stream()
                .map(transitMapper::toSafetyAlertResponse)
                .toList();
    }

    public List<DriverResponseDTO> getAllDrivers() {
        return driverRepository.findAll().stream()
                .map(transitMapper::toDriverResponse)
                .toList();
    }

    public List<DriverResponseDTO> getDriversOnDuty() {
        return driverRepository.findByOnDutyTrue().stream()
                .map(transitMapper::toDriverResponse)
                .toList();
    }

    public List<DriverResponseDTO> getAvailableReliefDrivers() {
        return driverRepository.findByOnDuty(false).stream()
                .map(transitMapper::toDriverResponse)
                .toList();
    }
}
